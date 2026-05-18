package top.kzre.neframework.network;

import icu.lyt0628.qs.proto.msg.v1.Envelope;
import reactor.core.publisher.Mono;
import top.kzre.neframework.util.Attribute;
import top.kzre.neframework.util.AttributeKey;

public interface Session {
    /** 会话唯一标识 */
    long sessionId();

    /** 发送一个 Envelope 消息，返回 Mono 表示发送完成 */
    Mono<Void> send(Envelope envelope);

    <T> Attribute<T> attr(AttributeKey<T> key);


}
