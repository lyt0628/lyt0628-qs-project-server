package icu.lyt0628.qs.core.util.messager;

import java.util.LinkedList;
import java.util.List;

class CompositeMessageListener implements MessageListener {
    private final List<MessageListener> listeners = new LinkedList<>();

    public void register(MessageListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void unregister(MessageListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    @Override
    public void onMessage(Message message) {
        for (MessageListener listener : listeners) {
            listener.onMessage(message);
        }
    }
}
