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
        // 防止重入
        if (!executing.compareAndSet(false, true)) {
            return Flux.error(new IllegalStateException("Coordinator is already running"));
        }

        if (tasks.isEmpty()) {
            executing.set(false);
            return Flux.just(ProgressEvent.completed("无任务"));
        }

        int totalComplex = tasks.stream().mapToInt(Task::complex).sum();
        AtomicLong completedComplex = new AtomicLong(0);
        AtomicBoolean hasRequiredFailed = new AtomicBoolean(false);
        int effectiveConcurrency = this.concurrency;

        Flux<ProgressEvent> eventStream = Flux.fromIterable(tasks)
                .flatMap(task -> executeSingleTaskParallel(task, totalComplex, completedComplex, hasRequiredFailed),
                        effectiveConcurrency)
                .takeUntil(event -> event.getType() == ProgressEvent.EventType.ERROR)
                .concatWith(Flux.defer(() -> {
                    if (hasRequiredFailed.get()) {
                        return Flux.just(ProgressEvent.failed("并行执行因必需任务失败终止"));
                    }
                    return Flux.just(ProgressEvent.completed("全部并行任务完成"));
                }));

        // 无论正常结束、错误还是取消，都要释放运行标志
        return eventStream
                .doFinally(signalType -> executing.set(false));
    }

    private Flux<ProgressEvent> executeSingleTaskParallel(Task task, int totalComplex,
                                                          AtomicLong completedComplex,
                                                          AtomicBoolean hasRequiredFailed) {
        return Flux.defer(() -> {
            // 任务开始
            ProgressEvent startEvt = ProgressEvent.updated(task.taskId(), 0.0f, "开始: " + task.displayName());

            // 任务内部进度 → 全局进度估算
            Flux<ProgressEvent> inner = task.task().get()
                    .map(tp -> {
                        long completedBefore = completedComplex.get();
                        float global = (completedBefore + tp.progress() * task.complex()) / totalComplex;
                        return ProgressEvent.updated(task.taskId(), Math.min(global, 1.0f), tp.message());
                    });

            // 执行并处理重试、超时、失败
            Mono<Void> done = inner.then()
                    .retryWhen(Retry.max(task.retry()).filter(throwable -> true))
                    .timeout(Duration.ofMillis((long) (task.timeout() * 1000)))
                    .onErrorResume(err -> {
                        if (task.required()) {
                            hasRequiredFailed.set(true);
                            // 返回空，后续通过 concatWith 添加 ERROR 事件
                            return Mono.empty();
                        } else {
                            completedComplex.addAndGet(task.complex());
                            return Flux.just(ProgressEvent.tracked(task.taskId(), task.displayName() + " 已跳过"))
                                    .then();
                        }
                    })
                    .doOnSuccess(v -> completedComplex.addAndGet(task.complex()));

            Flux<ProgressEvent> taskFlux = Flux.concat(
                    Flux.just(startEvt),
                    inner,
                    done.thenMany(Flux.empty())
            );

            // 如果该任务是必需任务且已失败，追加一个 ERROR 事件（takeUntil 会立即终止整个流）
            if (hasRequiredFailed.get()) {
                taskFlux = taskFlux.concatWith(
                        Flux.just(ProgressEvent.error("必需任务失败: " + task.taskId(), null))
                );
            }
            return taskFlux;
        });
    }
}