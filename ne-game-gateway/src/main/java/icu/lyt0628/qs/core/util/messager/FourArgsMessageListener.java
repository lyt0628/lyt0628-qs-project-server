package icu.lyt0628.qs.core.util.messager;

import icu.lyt0628.qs.util.QuadConsumer;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
class FourArgsMessageListener<T, R, U, V> implements MessageListener {
    private final QuadConsumer<T, R, U, V> action;


    @SuppressWarnings("unchecked")
    @Override
    public void onMessage(Message message) {
        if (message instanceof FourArgsMessage<?, ?, ?, ?> fourArgsMessage) {
            action.accept((T) fourArgsMessage.getFirst(), (R) fourArgsMessage.getSecond(), (U) fourArgsMessage.getThird(), (V) fourArgsMessage.getFour());
        } else {
            throw new MessageTypeMismatchException("expect TwoArgsMessage, but.");
        }
    }
}
