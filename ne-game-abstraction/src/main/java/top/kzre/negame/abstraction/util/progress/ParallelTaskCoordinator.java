package top.kzre.negame.abstraction.util.progress;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
public final class ParallelTaskCoordinator implements TaskCoordinator {

    private final AtomicBoolean executing = new AtomicBoolean(false);
    private final List<Task> tasks = new ArrayList<>();

    @Getter
    @Setter
    private int concurrency;

    public ParallelTaskCoordinator() {
        this.concurrency = Runtime.getRuntime().availableProcessors() * 2;
        log.debug("ParallelTaskCoordinator created with default concurrency: {}", this.concurrency);
    }

    @Override
    public void addTask(Task task) {
        if (executing.get()) {
            throw new IllegalStateException("Cannot add tasks while coordinator is running");
        }
        if (task != null) {
            tasks.add(task);
            log.debug("Task added: id={}, name={}, complex={}, required={}",
                    task.taskId(), task.displayName(), task.complex(), task.required());
        }
    }

    @Override
    public Flux<ProgressEvent> start() {
        if (!executing.compareAndSet(false, true)) {
            log.warn("Attempt to start coordinator that is already running");
            return Flux.error(new IllegalStateException("Coordinator is already running"));
        }

        if (tasks.isEmpty()) {
            executing.set(false);
            log.info("No tasks to execute, sending COMPLETED immediately");
            return Flux.just(ProgressEvent.completed("无任务"));
        }

        int totalComplex = tasks.stream().mapToInt(Task::complex).sum();
        if (totalComplex <= 0) {
            totalComplex = tasks.size();
            log.debug("Total complexity was <=0, adjusted to number of tasks: {}", totalComplex);
        }
        log.info("Starting coordinator with {} tasks, total complexity: {}, concurrency: {}",
                tasks.size(), totalComplex, concurrency);

        AtomicLong completedComplex = new AtomicLong(0);
        AtomicBoolean hasRequiredFailed = new AtomicBoolean(false);

        final int finalTotalComplex = totalComplex;
        return Flux.fromIterable(tasks)
                .flatMap(task -> executeSingleTask(task, finalTotalComplex, completedComplex, hasRequiredFailed),
                        concurrency)
                .takeUntil(event -> event.getType() == ProgressEvent.EventType.ERROR)
                .concatWith(Flux.defer(() -> {
                    if (hasRequiredFailed.get()) {
                        log.warn("Coordinator finished with FAILED status due to required task failure");
                        return Flux.just(ProgressEvent.failed("并行执行因必需任务失败终止"));
                    }
                    log.info("All tasks completed successfully, sending COMPLETED");
                    return Flux.just(ProgressEvent.completed("全部并行任务完成"));
                }))
                .doFinally(signalType -> {
                    log.debug("Coordinator stream finished with signal: {}", signalType);
                    executing.set(false);
                });
    }

    private Flux<ProgressEvent> executeSingleTask(Task task, int totalComplex,
                                                  AtomicLong completedComplex,
                                                  AtomicBoolean hasRequiredFailed) {
        int taskComplex = Math.max(0, task.complex());
        final int effectiveTotal = Math.max(1, totalComplex);

        return Flux.defer(() -> {
            log.info("Task [{}] starting: {}", task.taskId(), task.displayName());
            ProgressEvent startEvt = ProgressEvent.updated(task.taskId(), 0.0f, "开始: " + task.displayName());

            Flux<ProgressEvent> progressFlux = task.task().get()
                    .flatMap(tp -> {
                        if (tp.failed()) {
                            log.warn("Task [{}] reported failure via TaskProgress: {}", task.taskId(), tp.message());
                            return Flux.error(new RetryableException(tp.message()));
                        }
                        float innerProgress = Math.max(0.0f, Math.min(1.0f, tp.progress()));
                        long completedBefore = completedComplex.get();
                        float global = (completedBefore + innerProgress * taskComplex) / effectiveTotal;
                        global = Math.max(0.0f, Math.min(1.0f, global));
                        log.debug("Task [{}] progress: {} (global: {})", task.taskId(), innerProgress, global);
                        return Flux.just(ProgressEvent.updated(task.taskId(), global, tp.message()));
                    })
                    .retryWhen(Retry.max(task.retry())
                            .filter(throwable -> throwable instanceof RetryableException)
                            .doBeforeRetry(retrySignal -> log.info("Retrying task [{}], attempt {} of {}",
                                    task.taskId(), retrySignal.totalRetries() + 1, task.retry())))
                    .timeout(Duration.ofMillis((long) (task.timeout() * 1000)));

            Mono<ProgressEvent> successMono = Mono.fromCallable(() -> {
                long completed = completedComplex.get();
                float global = (completed + taskComplex) / (float) effectiveTotal;
                global = Math.max(0.0f, Math.min(1.0f, global));
                return ProgressEvent.updated(task.taskId(), global, task.displayName() + " 完成");
            }).doOnSuccess(v -> {
                long newCompleted = completedComplex.addAndGet(taskComplex);
                log.info("Task [{}] completed successfully. Completed complexity now: {} / {}",
                        task.taskId(), newCompleted, effectiveTotal);
            });

            return Flux.concat(
                            Mono.just(startEvt),
                            progressFlux,
                            successMono
                    )
                    .onErrorResume(err -> {
                        if (task.required()) {
                            log.error("Required task [{}] failed, marking coordinator as failed. Error: {}",
                                    task.taskId(), err.getMessage());
                            hasRequiredFailed.set(true);
                            return Flux.just(ProgressEvent.error("必需任务失败: " + task.taskId(), err));
                        } else {
                            long newCompleted = completedComplex.addAndGet(taskComplex);
                            log.warn("Non-required task [{}] failed, skipping. Completed complexity: {}",
                                    task.taskId(), newCompleted);
                            return Flux.just(ProgressEvent.tracked(task.taskId(), task.displayName() + " 已跳过"));
                        }
                    });
        });
    }
}