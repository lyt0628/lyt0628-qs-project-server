package icu.lyt0628.hierarchyconfigurer;

public interface StandaloneChildConfigurer<U extends V, V>
        extends ChildConfigurer<V> {
    void initSelf(U parent);

    void configParent(U parent);
}
