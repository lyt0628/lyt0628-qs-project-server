package icu.lyt0628.qs.util;

import java.util.Objects;

@FunctionalInterface
public interface QuadConsumer<T, U, S, V> {
    void accept(T t, U u, S s, V v);

    default QuadConsumer<T, U, S, V> andThen(QuadConsumer<? super T, ? super U, ? super S, ? super V> after) {
        Objects.requireNonNull(after);

        return (l, r, p, t) -> {
            accept(l, r, p, t);
            after.accept(l, r, p, t);
        };
    }
}
