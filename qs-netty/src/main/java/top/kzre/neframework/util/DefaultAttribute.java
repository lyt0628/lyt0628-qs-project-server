package top.kzre.neframework.util;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

/**
 * {@link Attribute} 的默认实现，基于 {@link AtomicReference} 提供线程安全存取。
 */
public class DefaultAttribute<T> implements Attribute<T> {

    private final AttributeKey<T> key;
    private final AtomicReference<T> value;

    public DefaultAttribute(AttributeKey<T> key) {
        this.key = key;
        this.value = new AtomicReference<>();
    }

    public DefaultAttribute(AttributeKey<T> key, T initialValue) {
        this.key = key;
        this.value = new AtomicReference<>(initialValue);
    }

    @Override
    public AttributeKey<T> key() {
        return key;
    }

    @Override
    public Optional<T> get() {
        return Optional.ofNullable(value.get());
    }

    @Override
    public void set(T newValue) {
        value.set(newValue);
    }

    @Override
    public Optional<T> getAndSet(T newValue) {
        return Optional.ofNullable(value.getAndSet(newValue));
    }

    @Override
    public Optional<T> setIfAbsent(T newValue) {
        // 使用 CAS 循环保证原子性，如果当前值为 null 则设置
        T prev = value.get();
        if (prev != null) {
            return Optional.of(prev);
        }
        if (value.compareAndSet(null, newValue)) {
            return Optional.empty();
        }
        // 如果 CAS 失败，说明其他线程已经设置了非空值，返回当前值
        return Optional.ofNullable(value.get());
    }

    @Override
    public boolean compareAndSet(T expect, T update) {
        return value.compareAndSet(expect, update);
    }

    @Override
    public String toString() {
        return "Attribute(" + key.name() + "=" + value.get() + ")";
    }
}