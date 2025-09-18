package icu.lyt0628.hierarchyconfigurer;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 *
 * @param <T> 构建目标
 * @param <U> 自身类型
 * @param <V> 自身类型的配置接口
 */
public abstract class ParentBuilderConfigurerBase<T, U extends V, V> implements Builder<T>{
    private final List<StandaloneChildConfigurer<U, V>> childConfigurers = new ArrayList<>();

    @SuppressWarnings("unchecked")
     public <R extends StandaloneChildConfigurer<U, V>> R apply(R configurer){
         childConfigurers.add(configurer);
         configurer.initSelf((U)this);
         return configurer;
    }

    @SuppressWarnings("unchecked")
    @Override
    public T build() {
        for (StandaloneChildConfigurer<U, V> childConfigurer : childConfigurers) {
            childConfigurer.configParent((U) this);
        }
        return doBuild();
    }

    protected abstract T doBuild();
}
