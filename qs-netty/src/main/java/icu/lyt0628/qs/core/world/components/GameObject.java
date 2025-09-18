package icu.lyt0628.qs.core.world.components;


import icu.lyt0628.qs.core.world.GameWorld;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface GameObject {
    GameWorld getWorld();
    String getName();
    List<ObjectBehaviour> getComponents();
    <T> boolean containsComponent(Class<T> clz);
    <T> Mono<T> getComponentReactively(Class<T> clz);
    <T> Flux<T> getComponentsReactively(Class<T> clz);
    <T> List<T> getComponents(Class<T> clz);
    <T> T getComponent(Class<T> clz);
    void  addComponent(ObjectBehaviour objectBehaviour);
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
