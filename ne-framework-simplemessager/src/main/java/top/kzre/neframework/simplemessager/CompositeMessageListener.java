package top.kzre.neframework.simplemessager;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 组合监听器，管理同一主题下的多个 MessageListener。
 * 使用 CopyOnWriteArrayList 保证迭代时无需加锁，且不会抛出 ConcurrentModificationException。
 */
public class CompositeMessageListener implements MessageListener {

    private final List<MessageListener> listeners = new CopyOnWriteArrayList<>();

    public void register(MessageListener listener) {
        listeners.add(listener);
    }

    public void unregister(MessageListener listener) {
        listeners.remove(listener);
    }

    @Override
    public void onMessage(Message message) {
        for (MessageListener listener : listeners) {
            listener.onMessage(message);
        }
    }

    public boolean isEmpty() {
        return listeners.isEmpty();
    }
}