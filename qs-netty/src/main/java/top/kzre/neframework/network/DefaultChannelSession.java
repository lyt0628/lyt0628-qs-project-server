package top.kzre.neframework.network;

import icu.lyt0628.qs.proto.msg.v1.Envelope;
import io.netty.channel.Channel;
import reactor.core.publisher.Mono;
import top.kzre.neframework.util.Attribute;
import top.kzre.neframework.util.AttributeKey;
import top.kzre.neframework.util.DefaultAttribute;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class DefaultChannelSession implements Session {

    private final Channel channel;
    private final long sessionId;
    private final ConcurrentMap<AttributeKey<?>, Attribute<?>> attributes = new ConcurrentHashMap<>();

    public DefaultChannelSession(Channel channel, long sessionId) {
        this.channel = channel;
        this.sessionId = sessionId;
    }

    @Override
    public long sessionId() { return sessionId; }

    @Override
    public Mono<Void> send(Envelope envelope) {
        return Mono.create(sink -> {
            channel.writeAndFlush(envelope).addListener(f -> {
                if (f.isSuccess()) sink.success();
                else sink.error(f.cause());
            });
        });
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> Attribute<T> attr(AttributeKey<T> key) {
        Attribute<?> existing = attributes.get(key);
        if (existing != null) {
            return (Attribute<T>) existing;
        }
        Attribute<T> newAttr = new DefaultAttribute<>(key);
        Attribute<?> old = attributes.putIfAbsent(key, newAttr);
        if (old != null) {
            return (Attribute<T>) old;
        }
        return newAttr;
    }

}