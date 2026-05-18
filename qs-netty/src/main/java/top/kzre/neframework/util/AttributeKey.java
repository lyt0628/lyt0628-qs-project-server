package top.kzre.neframework.util;

/**
 * 类型安全的 Session 属性键，模仿 Netty {@link io.netty.util.AttributeKey}。
 * 通过携带 Class<T> 信息，get/set 方法可直接推导类型，避免强制转型。
 *
 * @param <T> 属性值的类型
 */
public final class AttributeKey<T> {

    private final String name;

    private AttributeKey(String name) {
        this.name = name;

    }


    public static <T> AttributeKey<T> valueOf(String name) {
        return new AttributeKey<>(name);
    }

    public String name() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AttributeKey<?> that = (AttributeKey<?>) o;
        return name.equals(that.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }
}