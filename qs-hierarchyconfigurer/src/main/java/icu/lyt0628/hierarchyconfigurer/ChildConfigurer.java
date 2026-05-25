package icu.lyt0628.hierarchyconfigurer;

/**
 * 定义子配置器，能够返回父层级
 *
 * @param <T> 父层级接口
 */
public interface ChildConfigurer<T> {
    T and();
}
