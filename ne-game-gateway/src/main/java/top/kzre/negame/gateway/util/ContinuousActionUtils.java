package top.kzre.negame.gateway.util;

import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.action.Action;
import org.springframework.statemachine.config.configurers.StateConfigurer;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;

import java.util.function.Function;

/**
 * 持续任务工具类，用于在状态机某个状态活跃期间运行一个响应式 Flux，
 * 并在状态退出时自动取消订阅，释放资源。
 *
 * <h3>典型场景</h3>
 * 需要在某一状态下持续执行周期性任务（如轮询、心跳、动画循环、超时监控等），
 * 离开该状态时立即停止，避免后台任务泄漏或占用资源。
 *
 * <h3>快速使用</h3>
 * <pre>{@code
 * // 一行配置持续任务
 * ContinuousActionUtils.withContinuousTask(
 *     stateConfigurer,
 *     "PROCESSING",
 *     Flux.interval(Duration.ofSeconds(1))
 *         .doOnNext(tick -> System.out.println("processing..."))
 * );
 * }</pre>
 *
 * @author your-name
 */
public final class ContinuousActionUtils {

    private ContinuousActionUtils() {
        // 工具类，不允许实例化
    }

    // ==================== 进入动作：启动任务 ====================

    /**
     * 创建一个进入动作：订阅给定的 {@link Flux}，并将 {@link Disposable} 存入
     * {@code ExtendedState}，供退出动作取消。
     *
     * @param stateId  状态标识，用于在 ExtendedState 中生成唯一键
     * @param workFlux 需要在状态活跃期间持续运行的 Flux
     * @param <S>      状态类型
     * @param <E>      事件类型
     * @return 可传入 {@code stateEntry(S, Action)} 的 Action
     */
    public static <S, E> Action<S, E> startOnEnter(S stateId, Flux<?> workFlux) {
        return startOnEnter(stateId, context -> workFlux);
    }

    /**
     * 创建一个进入动作，通过 {@link Function} 根据当前状态上下文动态生成 Flux。
     * <p>
     * 该方法常用于需要利用进入状态时的事件、消息头等上下文信息来定制持续任务。
     * 注意：{@code workFluxProvider} 只在进入动作执行时调用一次。
     * 如果需要在任务运行期间动态读取变化的数据，应在返回的 Flux 内部
     * 通过 {@code context.getStateMachine().getExtendedState()} 等实时获取。
     * </p>
     *
     * @param stateId          状态标识
     * @param workFluxProvider 接收 StateContext，返回要持续运行的 Flux
     * @param <S>              状态类型
     * @param <E>              事件类型
     * @return 可传入 {@code stateEntry(S, Action)} 的 Action
     */
    public static <S, E> Action<S, E> startOnEnter(S stateId,
                                                   Function<StateContext<S, E>, Flux<?>> workFluxProvider) {
        return context -> {
            Flux<?> flux = workFluxProvider.apply(context);
            Disposable disposable = flux.subscribe();
            context.getExtendedState().getVariables().put(continuousKey(stateId), disposable);
        };
    }

    // ==================== 退出动作：停止任务 ====================

    /**
     * 创建一个退出动作：从 {@code ExtendedState} 中取出与该状态关联的
     * {@link Disposable}，并调用 {@link Disposable#dispose()} 取消订阅。
     *
     * @param stateId 状态标识
     * @param <S>     状态类型
     * @param <E>     事件类型
     * @return 可传入 {@code stateExit(S, Action)} 的 Action
     */
    public static <S, E> Action<S, E> stopOnExit(S stateId) {
        return context -> {
            String key = continuousKey(stateId);
            Disposable disposable = (Disposable) context.getExtendedState()
                    .getVariables().remove(key);
            if (disposable != null && !disposable.isDisposed()) {
                disposable.dispose();
            }
        };
    }

    // ==================== 一键配置 ====================

    /**
     * 一步到位：为指定状态绑定一个持续任务，进入时自动启动，退出时自动停止。
     * <p>
     * 内部使用正确的 API {@code stateEntry(S, Action)} 和
     * {@code stateExit(S, Action)} 注册动作，无需手动分别管理进入/退出动作。
     * </p>
     *
     * @param stateConfigurer 状态配置器，从 {@code states.withStates()} 获得
     * @param stateId         需要绑定持续任务的状态标识
     * @param workFlux        在状态激活期间持续运行的 Flux
     * @param <S>             状态类型
     * @param <E>             事件类型
     */
    public static <S, E> void withContinuousTask(StateConfigurer<S, E> stateConfigurer,
                                                 S stateId,
                                                 Flux<?> workFlux) {
        stateConfigurer
                .stateEntry(stateId, startOnEnter(stateId, workFlux))
                .stateExit(stateId, stopOnExit(stateId));
    }

    // ==================== 内部方法 ====================

    /**
     * 根据状态 ID 生成在 ExtendedState 中存储 Disposable 的唯一键。
     */
    private static <S> String continuousKey(S stateId) {
        return "CONTINUOUS_TASK_" + stateId;
    }
}