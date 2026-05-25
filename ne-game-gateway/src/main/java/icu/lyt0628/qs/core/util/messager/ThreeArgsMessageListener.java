package icu.lyt0628.qs.core.util.messager;

import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.util.TriConsumer;


@RequiredArgsConstructor
class ThreeArgsMessageListener<T, R, U> implements MessageListener {
    private final TriConsumer<T, R, U> action;

    @SuppressWarnings("unchecked")
    @Override
    public void onMessage(Message message) {
        if (message instanceof ThreeArgsMessage<?, ?, ?> threeArgsMessage) {
            action.accept((T) threeArgsMessage.getFirst(), (R) threeArgsMessage.getSecond(), (U) threeArgsMessage.getThird());
        } else {
            throw new MessageTypeMismatchException("expect TwoArgsMessage, but.");
        }
    }


}
