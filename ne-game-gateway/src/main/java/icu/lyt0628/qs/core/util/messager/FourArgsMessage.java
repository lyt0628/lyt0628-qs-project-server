package icu.lyt0628.qs.core.util.messager;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
class FourArgsMessage<T, R, U, V> implements Message {
    private final T first;
    private final R second;
    private final U third;
    private final V four;
}
