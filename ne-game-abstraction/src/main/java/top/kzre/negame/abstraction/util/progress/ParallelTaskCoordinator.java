package top.kzre.negame.abstraction.util.progress;

import lombok.Getter;
import lombok.Setter;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

public final class ParallelTaskCoordinator implements TaskCoordinator {

    private final AtomicBoolean executing = new AtomicBoolean(false);
    private final List<Task> tasks = new ArrayList<>();

    @Getter @Setter
    private int concurrency;

    public ParallelTaskCoordinator() {
        this.concurrency = Runtime.getRuntime().availableProcessors() * 2;
    }

    @Override
    public void addTask(Task task) {
        if (executing.get()) {
            throw new IllegalStateException("Cannot add tasks while coordinator is running");
        }
        if (task != null) tasks.add(task);
    }

    @Override
    public Flux<ProgressEvent> start() {
        if (!executing.compareAndSet(false, true)) {
            return Flux.error(new IllegalStateException("Coordinator is already running"));
        }

        if (tasks.isEmpty()) {
            executing.set(false);
            return Flux.just(ProgressEvent.completed("无任务"));
        }

        int totalComplex = tasks.stream().mapToInt(Task::complex).sum();
        if (totalComplex <= 0) {
            // 防御：如果所有任务的复杂度总和 <= 0，则直接按任务数量平均分配，但这里至少给一个正值避免除零
            totalComplex = tasks.size(); // 每个任务复杂度视为1
        }
        AtomicLong completedComplex = new AtomicLong(0);
        AtomicBoolean hasRequiredFailed = new AtomicBoolean(false);

        final int finalTotalComplex = totalComplex;
        return Flux.fromIterable(tasks)
                .flatMap(task -> executeSingleTask(task, finalTotalComplex, completedComplex, hasRequiredFailed),
                        concurrency)
                .takeUntil(event -> event.getType() == ProgressEvent.EventType.ERROR)
                .concatWith(Flux.defer(() -> {
                    if (hasRequiredFailed.get()) {
                        return Flux.just(ProgressEvent.failed("并行执行因必需任务失败终止"));
                    }
                    return Flux.just(ProgressEvent.completed("全部并行任务完成"));
                }))
                .doFinally(signalType -> executing.set(false));
    }

    private Flux<ProgressEvent> executeSingleTask(Task task, int totalComplex,
                                                  AtomicLong completedComplex,
                                                  AtomicBoolean hasRequiredFailed) {
        // 防御：复杂度和进度值不能为负数
        int taskComplex = Math.max(0, task.complex());
        // totalComplex 已经在 start 中保证 >0，但以防万一
        final int effectiveTotal = Math.max(1, totalComplex);

        return Flux.defer(() -> {
            ProgressEvent startEvt = ProgressEvent.updated(task.taskId(), 0.0f, "开始: " + task.displayName());

            // 内部进度流
            Flux<ProgressEvent> inner = task.task().get()
                    .flatMap(tp -> {
                        if (tp.failed()) {
                            return Flux.error(new RetryableException(tp.message()));
                        }
                        // 钳位内部进度到 [0,1]
                        float innerProgress = Math.max(0.0f, Math.min(1.0f, tp.progress()));
                        long completedBefore = completedComplex.get();
                        float global = (completedBefore + innerProgress * taskComplex) / effectiveTotal;
                        global = Math.max(0.0f, Math.min(1.0f, global));
                        return Flux.just(ProgressEvent.updated(task.taskId(), global, tp.message()));
                    });

            // 任务执行（重试、超时）
            Mono<Void> taskExecution = inner.then()
                    .retryWhen(Retry.max(task.retry())
                            .filter(throwable -> throwable instanceof RetryableException))
                    .timeout(Duration.ofMillis((long) (task.timeout() * 1000)));

            // 任务完成事件：基于当前已完成复杂度 + 本任务复杂度计算全局进度
            Flux<ProgressEvent> resultFlux = taskExecution
                    .then(Mono.fromCallable(() -> {
                        long completed = completedComplex.get(); // 其他任务已完成的，不含本任务
                        float global = (completed + taskComplex) / (float) effectiveTotal;
                        global = Math.max(0.0f, Math.min(1.0f, global));
                        return ProgressEvent.updated(task.taskId(), global, task.displayName() + " 完成");
                    }))
                    .doOnSuccess(v -> completedComplex.addAndGet(taskComplex))
                    .onErrorResume(err -> {
                        if (task.required()) {
                            hasRequiredFailed.set(true);
                            return Mono.just(ProgressEvent.error("必需任务失败: " + task.taskId(), err));
                        } else {
                            completedComplex.addAndGet(taskComplex);
                            return Mono.just(ProgressEvent.tracked(task.taskId(), task.displayName() + " 已跳过"));
                        }
                    })
                    .flux();

            return Flux.concat(
                    Flux.just(startEvt),
                    inner,
                    resultFlux
            );
        });
    }
}