package top.kzre.negame.world.world;

import lombok.Getter;
import lombok.Setter;
import reactor.core.Disposable;
import reactor.core.Disposables;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 世界主线程调度器，模仿 Unity 的 UpdateService 双队列交换模式。
 * <p>
 * 新任务一律加入 writeQueue；drain() 时原子交换 writeQueue 和 processQueue，
 * 然后只处理 processQueue 中的任务，处理期间新加入的任务会进入新的 writeQueue，
 * 避免单队列一次性清空导致的死循环问题。
 * <p>
 * 世界线程每帧调用一次 drain() 即可。
 */
public class WorldThreadScheduler implements Scheduler {

    // 双队列：writeQueue 接收新任务，processQueue 由 drain 取出处理
    private final AtomicReference<Queue<Runnable>> writeQueueRef;
    private final AtomicReference<Queue<Runnable>> processQueueRef;

    @Getter
    @Setter
    private volatile Thread worldThread;

    public WorldThreadScheduler() {
        this.writeQueueRef = new AtomicReference<>(new ConcurrentLinkedQueue<>());
        this.processQueueRef = new AtomicReference<>(new ConcurrentLinkedQueue<>());
    }

    // 保留旧构造函数兼容（若之前传入了 Queue，则将其作为初始 writeQueue）
    public WorldThreadScheduler(Queue<Runnable> initialQueue) {
        this.writeQueueRef = new AtomicReference<>(initialQueue != null ? initialQueue : new ConcurrentLinkedQueue<>());
        this.processQueueRef = new AtomicReference<>(new ConcurrentLinkedQueue<>());
    }

    /**
     * 判断当前线程是否是世界主线程。
     */
    public boolean isWorldThread() {
        return Thread.currentThread() == worldThread;
    }

    /**
     * 在世界线程中调用，消费本帧的所有待处理任务。
     * 通过原子交换队列，防止死循环。
     */
    public void drain() {
        if (!isWorldThread()) {
            throw new IllegalStateException("drain() must be called from the world thread");
        }
        // 原子交换：取出 writeQueue 并置入一个空的 processQueue
        Queue<Runnable> toProcess = writeQueueRef.getAndSet(processQueueRef.get());
        // 更新 processQueueRef 指向刚取出的队列（现在它成为要处理的队列）
        processQueueRef.set(toProcess);
        // 清空之前可能遗留的 processQueue（它刚刚被换入 writeQueue，但应该是空的）
        // 注意：writeQueueRef 现在指向原本的 processQueue，需要确保它是空的
        writeQueueRef.get().clear(); // 保险起见清空，避免旧任务残留

        // 处理当前帧的所有任务（只处理交换前累积的任务，新任务不会被执行）
        Queue<Runnable> queue = processQueueRef.get();
        Runnable task;
        while ((task = queue.poll()) != null) {
            task.run();
        }
        // 处理完毕后，processQueue 为空，准备下次交换
    }

    // ===== Scheduler 接口实现（任务均进入 writeQueue） =====

    @Override
    public Disposable schedule(Runnable task) {
        writeQueueRef.get().add(task);
        return () -> {
        };
    }

    @Override
    public Disposable schedule(Runnable task, long delay, TimeUnit unit) {
        if (delay <= 0) {
            return schedule(task);
        }
        // 延迟任务：由共享调度器在到期后将实际任务入队
        return Schedulers.parallel().schedule(() -> writeQueueRef.get().add(task), delay, unit);
    }

    @Override
    public Disposable schedulePeriodically(Runnable task, long initialDelay, long period, TimeUnit unit) {
        return Schedulers.parallel().schedulePeriodically(
                () -> writeQueueRef.get().add(task), initialDelay, period, unit);
    }

    @Override
    public Worker createWorker() {
        return new WorldWorker(writeQueueRef);
    }

    @Override
    public void dispose() {
        // 无需显式释放，队列可被 GC
    }

    @Override
    public boolean isDisposed() {
        return false;
    }

    // ===== Worker 实现（同样使用 writeQueueRef） =====

    static class WorldWorker implements Worker {
        private final AtomicReference<Queue<Runnable>> writeQueueRef;
        private final AtomicBoolean disposed = new AtomicBoolean(false);

        WorldWorker(AtomicReference<Queue<Runnable>> writeQueueRef) {
            this.writeQueueRef = writeQueueRef;
        }

        @Override
        public Disposable schedule(Runnable task) {
            if (disposed.get()) return Disposables.disposed();
            writeQueueRef.get().add(task);
            return () -> {
            };
        }

        @Override
        public Disposable schedule(Runnable task, long delay, TimeUnit unit) {
            if (disposed.get()) return Disposables.disposed();
            Schedulers.parallel().schedule(() -> {
                if (!disposed.get()) writeQueueRef.get().add(task);
            }, delay, unit);
            return () -> {
            };
        }

        @Override
        public Disposable schedulePeriodically(Runnable task, long initialDelay, long period, TimeUnit unit) {
            if (disposed.get()) return Disposables.disposed();
            Schedulers.parallel().schedulePeriodically(() -> {
                if (!disposed.get()) writeQueueRef.get().add(task);
            }, initialDelay, period, unit);
            return () -> {
            };
        }

        @Override
        public void dispose() {
            disposed.set(true);
        }

        @Override
        public boolean isDisposed() {
            return disposed.get();
        }
    }
}