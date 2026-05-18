package icu.lyt0628.qs.engine;


import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public interface GameObject {
    GameWorld getWorld();
    String getName();
    List<ObjectBehaviour> getComponents();
    <T> boolean containsComponent(Class<T> clz);

    @Deprecated
    <T> Flux<T> getComponentsReactively(Class<T> clz);
    <T> List<T> getComponents(Class<T> clz);
    <T> T getOrAddComponent(Class<T> clz, Supplier<T> creator);
    <T> T requireComponent(Class<T> clz);
    <T>Optional<T> findComponent(Class<T> clz);
    void  addComponent(ObjectBehaviour objectBehaviour);
    @Deprecated
    Flux<ObjectBehaviour> getComponentReactively();

    void start();
    void destroy();

    /**
     * 销毁一个组件
     */
    void destroy(ObjectBehaviour behaviour);
    void enable();
    void disable();

    boolean started();
    boolean enabled();

    Transform getTransform();
}
