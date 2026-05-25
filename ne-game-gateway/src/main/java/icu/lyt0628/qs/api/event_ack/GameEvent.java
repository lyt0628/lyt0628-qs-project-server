package icu.lyt0628.qs.api.event_ack;

/**
 * 以请求响应的方式向客户端发送消息
 * <p>
 * 对于行动等触发式*行为*, 尽量使用 请求响应的方式执行
 * 1. sc 方向的 request-response 模型(通知)
 * 2. 行为模组的额外参数传递 BehaviourModuleContext#header
 * <p>
 * TODO 接口默认实现，用来适配类型
 */
public interface GameEvent<T, R> {
    GameEventMessageConvertor<T, R> getConvertor();

    T getData();

    String getPath();

    boolean hasResponse();

}
