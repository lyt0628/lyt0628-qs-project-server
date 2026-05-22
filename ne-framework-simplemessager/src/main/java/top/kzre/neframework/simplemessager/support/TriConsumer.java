package top.kzre.neframework.simplemessager.support;

import java.util.Objects;

@FunctionalInterface
public interface TriConsumer<T, U, V> {
    void accept(T var1, U var2, V var3);

    default org.apache.commons.lang3.function.TriConsumer<T, U, V> andThen(org.apache.commons.lang3.function.TriConsumer<? super T, ? super U, ? super V> after) {
        Objects.requireNonNull(after);
        return (t, u, v) -> {
            this.accept(t, u, v);
            after.accept(t, u, v);
        };
    }
}
