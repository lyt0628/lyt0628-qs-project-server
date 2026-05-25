package top.kzre.negame.abstraction.util.progress;

import reactor.core.publisher.Flux;

/**
 * 任务协调器（Task Coordinator），负责并行执行多个 {@link Task}，
 * 并生成统一的全局进度事件流供展示或驱动状态机。
 * <p>
 * 典型使用场景：客户端进入世界时，需要并行执行角色初始化、世界创建与进入等多个子任务，
 * 协调器收集每个子任务的内部进度，合并为全局进度百分比，并在所有必需任务完成后发出
 * {@link ProgressEvent.EventType#COMPLETED} 事件；若任一必需任务失败，则发出
 * {@link ProgressEvent.EventType#FAILED} 事件，终止其余任务。
 * </p>
 *
 * <h3>内部组成（概念模型）</h3>
 * <ul>
 *   <li><b>任务列表</b>：通过 {@link #addTask(Task)} 添加的多个 {@link Task} 实例。
 *       每个任务包含复杂度权重、是否必需、重试次数、超时时间以及一个返回进度流的函数。</li>
 *   <li><b>并发控制</b>：通过 {@link #setConcurrency(int)} 设置最大同时执行的任务数，
 *       默认值为 {@code Runtime.getRuntime().availableProcessors() * 2}。</li>
 *   <li><b>全局进度计算</b>：协调器内部维护一个 {@code totalComplex} 和已完成复杂度的原子计数，
 *       根据每个任务内部进度事件 {@link TaskProgress} 实时估算全局进度（0.0 ~ 1.0）。</li>
 *   <li><b>错误处理与重试</b>：
 *       <ul>
 *         <li>当任务函数返回 {@link TaskProgress#failed()} 为 {@code true} 的事件时，
 *             协调器会抛出可重试异常 {@code RetryableException}，并根据任务的
 *             {@link Task#retry()} 次数进行重试。</li>
 *         <li>若任务抛出非重试异常（如未预期的运行时错误），则立即终止该任务，
 *             并根据任务的 {@link Task#required()} 决定是否终止整个协调器。</li>
 *       </ul>
 *   </li>
 *   <li><b>超时处理</b>：每个任务有独立的超时时间 {@link Task#timeout()}（秒），
 *       协调器通过 {@code timeout()} 操作符强制执行，超时会触发错误处理路径。</li>
 *   <li><b>事件流终结</b>：在所有任务完成或被终止后，协调器会追加一个最终事件：
 *       {@code COMPLETED} 或 {@code FAILED}，然后流结束。</li>
 * </ul>
 *
 * <h3>使用示例</h3>
 * <pre>{@code
 * // 1. 创建协调器
 * ParallelTaskCoordinator coordinator = new ParallelTaskCoordinator();
 * coordinator.setConcurrency(2); // 最多同时执行 2 个任务
 *
 * // 2. 添加任务
 * coordinator.addTask(new Task(
 *     "init_character",          // 任务ID
 *     "初始化角色",              // 展示名称
 *     1,                         // 复杂度权重
 *     true,                      // 必需任务
 *     0,                         // 重试次数
 *     10.0f,                     // 超时（秒）
 *     () -> Flux.just(new TaskProgress("init_character", "角色就绪", 1.0f, false))
 * ));
 *
 * coordinator.addTask(new Task(
 *     "enter_world",
 *     "进入世界",
 *     5,
 *     true,
 *     0,
 *     30.0f,
 *     () -> createAndEnterWorld() // 返回 Flux<TaskProgress>
 * ));
 *
 * // 3. 启动协调器，获取全局进度事件流
 * Flux<ProgressEvent> progressFlux = coordinator.start();
 *
 * // 4. 订阅进度流，处理各个事件
 * progressFlux.subscribe(event -> {
 *     switch (event.getType()) {
 *         case UPDATED:
 *             // 更新进度条 UI
 *             updateProgressBar(event.getProgress(), event.getMessage());
 *             break;
 *         case COMPLETED:
 *             // 全部成功，进入世界
 *             transitionToWorld();
 *             break;
 *         case FAILED:
 *             // 失败处理
 *             showError(event.getMessage());
 *             break;
 *         case ERROR:
 *         case TRACKED:
 *             // 可选的详细事件处理
 *             break;
 *     }
 * });
 * }</pre>
 *
 * <h3>任务进度协议</h3>
 * 每个 {@link Task} 内部返回的 {@link Flux} 应发出 {@link TaskProgress} 对象，
 * 其中：
 * <ul>
 *   <li>{@code progress} 取值范围 0.0 ~ 1.0，表示该任务自身的完成度。</li>
 *   <li>{@code message} 为可读描述，用于客户端展示。</li>
 *   <li>{@code failed} 为 {@code true} 时表示该任务可控失败，协调器将尝试重试。</li>
 * </ul>
 * 任务也可以直接抛出异常来表示不可恢复的错误，此时协调器不会重试。
 *
 * <h3>全局进度事件</h3>
 * 协调器会将每个任务的内部 {@link TaskProgress} 转换为全局 {@link ProgressEvent}，
 * 全局进度 = Σ(已完成任务复杂度 + 当前任务进度 × 当前任务复杂度) / 总复杂度。
 * 事件类型包括：
 * <ul>
 *   <li>{@link ProgressEvent.EventType#UPDATED} —— 进度更新，携带全局进度百分比。</li>
 *   <li>{@link ProgressEvent.EventType#COMPLETED} —— 所有必需任务成功完成。</li>
 *   <li>{@link ProgressEvent.EventType#FAILED} —— 至少一个必需任务失败。</li>
 *   <li>{@link ProgressEvent.EventType#ERROR} —— 某个任务发生未捕获异常（内部用，会被 FAILED 取代）。</li>
 *   <li>{@link ProgressEvent.EventType#TRACKED} —— 非必需任务失败被跳过（不影响整体结果）。</li>
 * </ul>
 *
 * @see Task
 * @see TaskProgress
 * @see ProgressEvent
 */
public interface TaskCoordinator {

    /**
     * 向协调器添加一个待执行的任务。必须在调用 {@link #start()} 之前添加。
     * 一旦启动后，不能再添加任务，否则抛出 {@link IllegalStateException}。
     *
     * @param task 要添加的任务，不能为 {@code null}（会被忽略）
     * @throws IllegalStateException 如果协调器已启动
     */
    void addTask(Task task);

    /**
     * 启动协调器，开始执行所有已添加的任务，并返回一个全局进度事件流。
     * <p>
     * 该流是冷的（cold），每次订阅都会重新执行一次所有任务（由于内部使用 {@code defer}），
     * 但通常预期只订阅一次。内部使用 {@code AtomicBoolean} 防止重入，
     * 多次调用会返回错误流。
     * </p>
     * <p>
     * 流会经历以下生命周期：
     * <ol>
     *   <li>并行启动所有任务（受并发数限制）。</li>
     *   <li>每个任务发出内部进度事件（UPDATED）。</li>
     *   <li>当任一必需任务失败时，立即发送 ERROR 事件并取消其他任务。</li>
     *   <li>所有任务完成后（或被取消后），追加 COMPLETED 或 FAILED 事件。</li>
     *   <li>流结束（complete 或 error）。</li>
     * </ol>
     * </p>
     *
     * @return 全局进度事件流，不会为 {@code null}
     */
    Flux<ProgressEvent> start();

    /**
     * 获取当前最大并发任务数。
     *
     * @return 并发数，默认为 CPU 核心数 × 2
     */
    int getConcurrency();

    /**
     * 设置最大并发任务数。必须在 {@link #start()} 之前调用。
     *
     * @param concurrency 并发数，建议 ≥ 1
     */
    void setConcurrency(int concurrency);
}