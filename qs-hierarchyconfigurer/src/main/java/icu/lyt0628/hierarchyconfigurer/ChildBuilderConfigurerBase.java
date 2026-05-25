package icu.lyt0628.hierarchyconfigurer;

/**
 * @param <S> 父配置器类型
 * @param <I> 父配置器接口
 * @param <T> 构造目标
 * @param <U> 自身类型
 * @param <V> 自身接口
 */
public abstract class ChildBuilderConfigurerBase<S extends I, I, T, U extends V, V>
        extends ParentBuilderConfigurerBase<T, U, V>
        implements StandaloneChildConfigurer<S, I> {

    private S parent;

    @Override
    public void initSelf(S parent) {
        this.parent = parent;
    }

    @Override
    public void configParent(S parent) {

    }

    @Override
    public I and() {
        return parent;
    }
}
