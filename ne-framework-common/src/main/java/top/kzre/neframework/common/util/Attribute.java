package top.kzre.neframework.common.util;

import java.util.Optional;

/**
 * 对 {@link AttributeKey} 关联的值的原子访问接口。
 * 模仿 Netty 的设计，但 get 等读操作返回 Optional 以更明确地处理空值。
 */
public interface Attribute<T> {

    /**
     * 返回此属性对应的键
     */
    AttributeKey<T> key();

    /**
     * 获取当前值，可能为 {@link Optional#empty()}
     */
    Optional<T> get();

    /**
     * 设置值
     */
    void set(T value);

    /**
     * 设置新值并返回旧值
     */
    Optional<T> getAndSet(T value);

    /**
     * 如果当前值为空，则设置新值并返回 empty；否则返回当前值
     */
    Optional<T> setIfAbsent(T value);

    /**
     * 原子比较并设置，若当前值等于 expect，则更新为 update 并返回 true
     */
    boolean compareAndSet(T expect, T update);
}