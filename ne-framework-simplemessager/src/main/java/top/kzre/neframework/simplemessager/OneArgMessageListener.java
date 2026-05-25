package top.kzre.neframework.simplemessager;


import lombok.RequiredArgsConstructor;

import java.util.function.Consumer;

@RequiredArgsConstructor
class OneArgMessageListener<T> implements MessageListener {
    private final Consumer<T> action;

    @SuppressWarnings("unchecked")
    @Override
    public void onMessage(Message message) {
        if (message instanceof OneArgMessage<?> oneArgMessage) {
            action.accept((T) oneArgMessage.getValue());
        } else {
            throw new MessageTypeMismatchException("expect OneArgMessage, but.");
        }
    }
}
