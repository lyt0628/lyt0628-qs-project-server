package top.kzre.neframework.envelope;


import top.kzre.neframework.common.util.Attribute;
import top.kzre.neframework.common.util.AttributeKey;

import java.util.function.Consumer;

public interface ISession extends RegisteredRequestSenderClient, StreamClient {
    <T> Attribute<T> attr(AttributeKey<T> key);

    /**
     * 注册一个关闭回调，当底层连接关闭时触发。
     * 注意：回调应设计为幂等且非阻塞，避免延长关闭过程。
     */
    void addCloseListener(Consumer<ISession> callback);

    /**
     * 移除之前注册的回调（可选实现）。
     */
    void removeCloseListener(Consumer<ISession> callback);
}
