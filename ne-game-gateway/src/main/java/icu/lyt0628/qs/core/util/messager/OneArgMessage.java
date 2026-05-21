package icu.lyt0628.qs.core.util.messager;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
class OneArgMessage<T> implements Message {
    private T value;
}