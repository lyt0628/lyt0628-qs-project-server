package top.kzre.neframework.simplemessager;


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
