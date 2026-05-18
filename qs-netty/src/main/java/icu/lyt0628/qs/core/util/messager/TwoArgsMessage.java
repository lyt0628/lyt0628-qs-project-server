package icu.lyt0628.qs.core.util.messager;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
class TwoArgsMessage<T, R> implements Message {
    private final T first;
    private final R second;
}
