package icu.lyt0628.hierarchyconfigurer;

public class ChildConfigurerBase<U extends V, V> implements StandaloneChildConfigurer<U, V> {

    private U parent;

    @Override
    public void initSelf(U parent) {
        this.parent = parent;
    }

    @Override
    public void configParent(U parent) {

    }

    @Override
    public V and() {
        return parent;
    }
}
