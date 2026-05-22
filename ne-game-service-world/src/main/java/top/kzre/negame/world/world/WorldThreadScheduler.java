package top.kzre.negame.world.world;

import lombok.Getter;
import lombok.Setter;
import reactor.core.Disposable;
import reactor.core.Disposables;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;

import java.util.Queue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class WorldThreadScheduler implements Scheduler {

    private final Queue<Runnable> taskQueue;

    @Getter
    @Setter
    private volatile Thread worldThread; // 世界主线程引用

    public WorldThreadScheduler(Queue<Runnable> taskQueue) {
        this.taskQueue = taskQueue;
    }

    /**
     * 判断当前线程是否是世界主线程。
     */
    public boolean isWorldThread() {
        return Thread.currentThread() == worldThread;
    }

    /**
     * 消费任务队列中的所有任务（必须在世界线程调用）。
     */
    public void drain() {
        if (!isWorldThread()) {
            throw new IllegalStateException("drain() must be called from the world thread");
        }
        Runnable task;
        while ((task = taskQueue.poll()) != null) {
            task.run();
        }
    }

    // ===== Scheduler 接口实现 =====
    @Override
    public Disposable schedule(Runnable task) {
        taskQueue.add(task);
        return () -> {};
    }

    @Override
    public Disposable schedule(Runnable task, long delay, TimeUnit unit) {
        if (delay <= 0) {
            return schedule(task);
        }
        // 延迟任务用共享调度器执行，到期后将实际任务入队
        return Schedulers.parallel().schedule(() -> taskQueue.add(task), delay, unit);
    }

    @Override
    public Disposable schedulePeriodically(Runnable task, long initialDelay, long period, TimeUnit unit) {
        return Schedulers.parallel().schedulePeriodically(
                () -> taskQueue.add(task), initialDelay, period, unit);
    }

    @Override
    public Worker createWorker() {
        return new WorldWorker(taskQueue);
    }

    @Override
    public void dispose() { /* 无资源需要释放 */ }

    @Override
    public boolean isDisposed() { return false; }

    static class WorldWorker implements Worker {
        private final Queue<Runnable> taskQueue;
        private final AtomicBoolean disposed = new AtomicBoolean(false);

        WorldWorker(Queue<Runnable> taskQueue) {
            this.taskQueue = taskQueue;
        }

        @Override
        public Disposable schedule(Runnable task) {
            if (disposed.get()) return Disposables.disposed();
            taskQueue.add(task);
            return () -> {};
        }

        @Override
        public Disposable schedule(Runnable task, long delay, TimeUnit unit) {
            if (disposed.get()) return Disposables.disposed();
            Schedulers.parallel().schedule(() -> {
                if (!disposed.get()) taskQueue.add(task);
            }, delay, unit);
            return () -> {};
        }

        @Override
        public Disposable schedulePeriodically(Runnable task, long initialDelay, long period, TimeUnit unit) {
            if (disposed.get()) return Disposables.disposed();
            Schedulers.parallel().schedulePeriodically(() -> {
                if (!disposed.get()) taskQueue.add(task);
            }, initialDelay, period, unit);
            return () -> {};
        }

        @Override
        public void dispose() { disposed.set(true); }

        @Override
        public boolean isDisposed() { return disposed.get(); }
    }
}