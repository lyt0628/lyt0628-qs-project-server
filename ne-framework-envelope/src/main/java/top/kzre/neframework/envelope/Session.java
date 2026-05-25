package top.kzre.neframework.envelope;

import io.netty.channel.ChannelHandlerContext;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import top.kzre.neframework.common.util.Attribute;
import top.kzre.neframework.common.util.AttributeKey;
import top.kzre.neframework.common.util.DefaultAttribute;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

@Slf4j
public class Session implements ISession {
    @Getter
    private final ChannelHandlerContext channelCtx;
    private final ChannelRequestSender channelRequestSender;
    private final List<Consumer<ISession>> closeListeners = new CopyOnWriteArrayList<>();
    private final ConcurrentMap<AttributeKey<?>, Attribute<?>> attributes = new ConcurrentHashMap<>();


    Session(ChannelHandlerContext channelCtx, ChannelRequestSender pendingManager) {
        this.channelCtx = channelCtx;
        this.channelRequestSender = pendingManager;
    }

    @Override
    public PushStream openPushStream(int messageType) {
        return new PushStreamEmitter(channelCtx, messageType);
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

    @Override
    public void addCloseListener(Consumer<ISession> callback) {
        if (callback == null) {
            return;
        }
        closeListeners.add(callback);
    }

    @Override
    public void removeCloseListener(Consumer<ISession> callback) {
        if (callback == null) {
            return;
        }
        closeListeners.remove(callback);
    }

    void notifyChannelClose() {
        channelRequestSender.cancelAll(new RuntimeException("Connection closed"));

        for (Consumer<ISession> closeListener : closeListeners) {
            closeListener.accept(this);
        }
    }

    @Override
    public RegisteredRequestSender createRegisteredSender(InternalRequestRegistry registry) {
        return new DefaultRegisteredRequestSender(channelRequestSender, channelRequestSender, registry);
    }
}