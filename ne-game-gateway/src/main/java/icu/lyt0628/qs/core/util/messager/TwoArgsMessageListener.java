package icu.lyt0628.qs.core.util.messager;

import lombok.RequiredArgsConstructor;

import java.util.function.BiConsumer;

@RequiredArgsConstructor
class TwoArgsMessageListener<T, R> implements MessageListener {
    private final BiConsumer<T, R> action;


    @SuppressWarnings("unchecked")
    @Override
    public void onMessage(Message message) {
        if (message instanceof TwoArgsMessage<?, ?> twoArgsMessage) {
            action.accept((T) twoArgsMessage.getFirst(), (R) twoArgsMessage.getSecond());
        } else {
            throw new MessageTypeMismatchException("expect TwoArgsMessage, but.");
        }
    }
}
