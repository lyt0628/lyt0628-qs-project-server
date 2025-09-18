package icu.lyt0628.qs.core.world.components;

import icu.lyt0628.qs.core.world.GameWorld;
import lombok.Getter;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;


public class GameObjectImpl implements GameObject {
    @Getter
    private final String name;
    @Getter
    private final Transform transform;
    private final ConcurrentLinkedDeque<ObjectBehaviour> behaviours = new ConcurrentLinkedDeque<>();
    private boolean started; // 同步
    private boolean enabled;
    @Getter
    private final GameWorld world;
    public GameObjectImpl(String name, Transform transform, GameWorld world){
        this.name = name;
        this.transform = transform;
        this.world = world;
        behaviours.add(transform);
        transform.setGameObject(this);
    }


    @Override
    public <T> boolean containsComponent(Class<T> clz) {
        return getComponentReactively(clz).blockOptional().isPresent();
    }

    @Override
    public <T> Mono<T> getComponentReactively(Class<T> clz) {
        return Flux.fromIterable(behaviours)
                .filter(b->clz.isAssignableFrom(b.getClass()))
                .next()
                .cast(clz);
    }

    @Override
    public <T> T getComponent(Class<T> clz) {
        return getComponentReactively(clz).block();
    }

    @Override
    public void addComponent(ObjectBehaviour objectBehaviour) {
        if(objectBehaviour instanceof ObjectBehaviourBase behaviour){
            behaviours.add(objectBehaviour);
            behaviour.setGameObject(this);
            if(started){
                behaviour.start();
                if(enabled){
                    behaviour.enable();
                }
            }
        }

    }

    public List<ObjectBehaviour> getComponents()
    {
        return behaviours.stream().toList();
    }

    public <T> Flux<T> getComponentsReactively(Class<T> clz){
        return Flux.fromIterable(behaviours)
                .filter(b->clz.isAssignableFrom(b.getClass()))
                .cast(clz);
    }
    public <T> List<T> getComponents(Class<T> clz){
        return getComponentsReactively(clz).collectList().block();
    }

    public Flux<ObjectBehaviour> getComponentReactively() {
        return Flux.fromIterable(behaviours);
    }

    @Override
    public void start() {
        started = true;
        enabled = true;
        ObjectBehaviour[] bs = new ObjectBehaviour[behaviours.size()];
        behaviours.toArray(bs);
        for (ObjectBehaviour b : bs) {
            b.start();
        }

        if(enabled) {
            enable();
        }
    }

    @Override
    public void destroy() {
        if(enabled()){
            disable();
        }
        started = false;
        for (ObjectBehaviour behaviour : behaviours) {
            if(enabled()){
                behaviour.onDestroy();
            }
        }
    }

    @Override
    public void destroy(ObjectBehaviour behaviour) {
        // 这里应该丢异常的，
        assert behaviour.getGameObject() == this;

        behaviour.onDestroy();
        this.behaviours.remove(behaviour);
    }

    @Override
    public void enable() {
        enabled = true;
        ObjectBehaviour[] bs = new ObjectBehaviour[behaviours.size()];
        behaviours.toArray(bs);
        for (ObjectBehaviour b : bs) {
           if(enabled()){
               b.enable();
           }
        }
    }

    @Override
    public void disable() {
        enabled = false;
        ObjectBehaviour[] bs = new ObjectBehaviour[behaviours.size()];
        behaviours.toArray(bs);
        for (ObjectBehaviour b : bs) {
            if(enabled()){
                b.disable();
            }
        }
    }

    @Override
    public boolean started() {
        return started;
    }

    @Override
    public boolean enabled() {
        return enabled;
    }
}
