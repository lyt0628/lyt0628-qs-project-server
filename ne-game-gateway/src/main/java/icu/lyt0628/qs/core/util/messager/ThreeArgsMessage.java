package icu.lyt0628.qs.core.util.messager;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
class ThreeArgsMessage<T, R, U> implements Message {
    private final T first;
    private final R second;
    private final U third;

}
