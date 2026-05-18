package top.kzre.neframework.common.util;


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