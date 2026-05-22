package top.kzre.neframework.simplemessager;


import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
class ThreeArgsMessage<T, R, U> implements Message {
    private final T first;
    private final R second;
    private final U third;

}
