package top.kzre.neframework.core;

/**
 * 携带上下文的事件抽象。
 * 事件体由业务定义，上下文（Entity）由框架注入。
 */
public interface ContextEvent<T> {
    /**
     * 业务事件体
     */
    T getEvent();

    /**
     * 当前实体上下文
     */
    Entity getContext();
}