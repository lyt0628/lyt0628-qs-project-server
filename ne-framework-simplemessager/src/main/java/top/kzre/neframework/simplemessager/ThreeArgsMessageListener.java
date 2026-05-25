package top.kzre.neframework.simplemessager;


import lombok.RequiredArgsConstructor;
import top.kzre.neframework.simplemessager.support.TriConsumer;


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
