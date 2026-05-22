package top.kzre.neframework.simplemessager;


import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
class TwoArgsMessage<T, R> implements Message {
    private final T first;
    private final R second;
}
