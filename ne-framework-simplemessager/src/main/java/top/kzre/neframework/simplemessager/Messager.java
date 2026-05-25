package top.kzre.neframework.simplemessager;


import top.kzre.neframework.simplemessager.support.QuadConsumer;
import top.kzre.neframework.simplemessager.support.TriConsumer;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * 简单的内存消息中心，用于一些简单事件的解耦
 * 比如说 角色死亡事件，自动增加金币等，故事点前进
 * <p>
 * TODO 移到独立的 构件中
 */
public interface Messager {
    void addListener(String topic, MessageListener listener);

    void removeListener(String topic, MessageListener listener);

    void broadcast(String topic, Message message);

    // 方便方法也放在接口里
    <T> void broadcast(String topic, T arg1);

    <T> Disposable addListener(String topic, Consumer<T> action);

    <T, R> void broadcast(String topic, T arg1, R arg2);

    <T, R> Disposable addListener(String topic, BiConsumer<T, R> action);

    <T, R, U> void broadcast(String topic, T arg1, R arg2, U arg3);

    <T, R, U> Disposable addListener(String topic, TriConsumer<T, R, U> action);

    <T, R, U, V> void broadcast(String topic, T arg1, R arg2, U arg3, V arg4);

    <T, R, U, V> Disposable addListener(String topic, QuadConsumer<T, R, U, V> action);
}