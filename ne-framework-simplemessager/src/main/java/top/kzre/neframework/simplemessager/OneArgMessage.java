package top.kzre.neframework.simplemessager;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
class OneArgMessage<T> implements Message {
    private T value;
}