package top.kzre.neframework.core;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * {@link ContextEvent} 的默认实现，通过构造直接绑定事件与上下文。
 */
@Getter
@AllArgsConstructor
public class DefaultContextEvent<T> implements ContextEvent<T> {
    private final T event;
    private final Entity context;
}