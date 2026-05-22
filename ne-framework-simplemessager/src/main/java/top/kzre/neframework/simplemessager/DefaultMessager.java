package top.kzre.neframework.simplemessager;

import lombok.RequiredArgsConstructor;
import top.kzre.neframework.simplemessager.support.QuadConsumer;
import top.kzre.neframework.simplemessager.support.TriConsumer;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class DefaultMessager implements Messager {

    private final ConcurrentHashMap<String, CompositeMessageListener> listenerMap = new ConcurrentHashMap<>();

    @Override
    public void addListener(String topic, MessageListener listener) {
        CompositeMessageListener composite = listenerMap.computeIfAbsent(topic, k -> new CompositeMessageListener());
        composite.register(listener);
    }

    @Override
    public void removeListener(String topic, MessageListener listener) {
        CompositeMessageListener composite = listenerMap.get(topic);
        if (composite != null) {
            composite.unregister(listener);
            // 如果该主题下已经没有监听器，则移除整个条目，防止内存泄漏
            if (composite.isEmpty()) {
                listenerMap.remove(topic, composite);
            }
        }
    }

    @Override
    public void broadcast(String topic, Message message) {
        CompositeMessageListener composite = listenerMap.get(topic);
        if (composite != null) {
            composite.onMessage(message);
        }
    }

    // 泛型便捷方法
    @Override
    public <T> void broadcast(String topic, T arg1) {
        broadcast(topic, new OneArgMessage<>(arg1));
    }

    @Override
    public <T> Disposable addListener(String topic, Consumer<T> action) {
        var listener = new OneArgMessageListener<>(action);
        addListener(topic, listener);
        return new DisposableListener(this, topic, listener);
    }

    @Override
    public <T, R> void broadcast(String topic, T arg1, R arg2) {
        broadcast(topic, new TwoArgsMessage<>(arg1, arg2));
    }

    @Override
    public <T, R> Disposable addListener(String topic, BiConsumer<T, R> action) {
        var listener = new TwoArgsMessageListener<>(action);
        addListener(topic, listener);
        return new DisposableListener(this, topic, listener);
    }

    @Override
    public <T, R, U> void broadcast(String topic, T arg1, R arg2, U arg3) {
        broadcast(topic, new ThreeArgsMessage<>(arg1, arg2, arg3));
    }

    @Override
    public <T, R, U> Disposable addListener(String topic, TriConsumer<T, R, U> action) {
        var listener = new ThreeArgsMessageListener<>(action);
        addListener(topic, listener);
        return new DisposableListener(this, topic, listener);
    }

    @Override
    public <T, R, U, V> void broadcast(String topic, T arg1, R arg2, U arg3, V arg4) {
        broadcast(topic, new FourArgsMessage<>(arg1, arg2, arg3, arg4));
    }

    @Override
    public <T, R, U, V> Disposable addListener(String topic, QuadConsumer<T, R, U, V> action) {
        var listener = new FourArgsMessageListener<>(action);
        addListener(topic, listener);
        return new DisposableListener(this, topic, listener);
    }

    @RequiredArgsConstructor
    private static class DisposableListener implements Disposable {
        private final Messager messager;
        private final String topic;
        private final MessageListener listener;

        @Override
        public void dispose() {
            messager.removeListener(topic, listener);
        }
    }
}