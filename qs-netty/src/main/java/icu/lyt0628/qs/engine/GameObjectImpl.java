package icu.lyt0628.qs.engine;

import lombok.Getter;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.function.Supplier;

public class GameObjectImpl implements GameObject {
    @Getter
    private final String name;
    @Getter
    private final Transform transform;
    private final ConcurrentLinkedDeque<ObjectBehaviour> behaviours = new ConcurrentLinkedDeque<>();
    private boolean started;
    private boolean enabled;
    @Getter
    private final GameWorld world;

    private boolean destroyed = false;

    public GameObjectImpl(String name, Transform transform, GameWorld world) {
        this.name = name;
        this.transform = transform;
        this.world = world;
        behaviours.add(transform);
        transform.setGameObject(this);
    }

    @Override
    public <T> boolean containsComponent(Class<T> clz) {
        return findComponent(clz).isPresent();
    }

    @Override
    public <T> T requireComponent(Class<T> clz) {
        Optional<T> optional = findComponent(clz);
        if (optional.isEmpty()) {
            throw new IllegalStateException("Component not found: " + clz.getName());
        }
        return optional.get();
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> Optional<T> findComponent(Class<T> clz) {
        return behaviours.stream()
                .filter(b -> clz.isAssignableFrom(b.getClass()))
                .map(obj -> (T) obj)
                .findFirst();
    }

    @Override
    public void addComponent(ObjectBehaviour objectBehaviour) {
        if (objectBehaviour instanceof ObjectBehaviourBase behaviour) {
            behaviours.add(behaviour);
            behaviour.setGameObject(this);
            if (started) {
                behaviour.start();
                if (enabled) {
                    behaviour.enable();
                }
            }
        } else {
            // 不支持的组件类型直接拒绝添加
            throw new IllegalArgumentException("Only ObjectBehaviourBase subclasses can be added");
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getOrAddComponent(Class<T> clz, Supplier<T> creator) {
        // 快速非同步检查
        Optional<T> existing = findComponent(clz);
        if (existing.isPresent()) {
            return existing.get();
        }

        synchronized (this) {
            // 双重检查
            existing = findComponent(clz);
            if (existing.isPresent()) {
                return existing.get();
            }

            T component = creator.get();
            if (component == null) {
                throw new IllegalArgumentException("Creator returned null component");
            }

            if (component instanceof ObjectBehaviourBase behaviour) {
                behaviours.add(behaviour);
                behaviour.setGameObject(this);
                if (started) {
                    behaviour.start();
                    if (enabled) {
                        behaviour.enable();
                    }
                }
            } else if (component instanceof ObjectBehaviour) {
                // 不是 ObjectBehaviourBase，只简单添加（无法自动设置 gameObject 等）
                behaviours.add((ObjectBehaviour) component);
            } else {
                throw new IllegalArgumentException(
                        "Component must implement ObjectBehaviour, got: " + component.getClass().getName());
            }
            return component;
        }
    }

    public List<ObjectBehaviour> getComponents() {
        return behaviours.stream().toList();
    }

    public <T> Flux<T> getComponentsReactively(Class<T> clz) {
        return Flux.fromIterable(behaviours)
                .filter(b -> clz.isAssignableFrom(b.getClass()))
                .cast(clz);
    }

    public <T> List<T> getComponents(Class<T> clz) {
        return getComponentsReactively(clz).collectList().block();
    }

    public Flux<ObjectBehaviour> getComponentReactively() {
        return Flux.fromIterable(behaviours);
    }

    @Override
    public void start() {
        started = true;
        enabled = true;
        ObjectBehaviour[] bs = behaviours.toArray(new ObjectBehaviour[0]);
        for (ObjectBehaviour b : bs) {
            b.start();
        }
        if (enabled) {
            enable();
        }
    }

    @Override
    public void destroy() {
        if (enabled()) {
            disable();
        }
        started = false;
        ObjectBehaviour[] bs = behaviours.toArray(new ObjectBehaviour[0]);
        for (ObjectBehaviour behaviour : bs) {
            // 注意：此时 enabled 为 false，但为了安全仍然调用 onDestroy
            behaviour.onDestroy();
        }
        behaviours.clear();
        this.destroyed = true;
    }

    @Override
    public void destroy(ObjectBehaviour behaviour) {
        assert behaviour.getGameObject() == this;
        behaviour.onDestroy();
        this.behaviours.remove(behaviour);
    }

    @Override
    public void enable() {
        enabled = true;
        ObjectBehaviour[] bs = behaviours.toArray(new ObjectBehaviour[0]);
        for (ObjectBehaviour b : bs) {
            if (enabled()) {
                b.enable();
            }
        }
    }

    @Override
    public void disable() {
        enabled = false;
        ObjectBehaviour[] bs = behaviours.toArray(new ObjectBehaviour[0]);
        for (ObjectBehaviour b : bs) {
            if (enabled()) {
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

    public boolean isDestroyed() {
        return destroyed;
    }

    @Override
    public boolean equals(Object obj) {
        // 销毁后，与 null 比较返回 true，否则引用比较
        if (this.destroyed) {
            return obj == null;
        }
        return this == obj;
    }

    @Override
    public int hashCode() {
        // 保持与 equals 一致：正常状态用默认 hashCode，销毁后所有对象等价于 null
        return destroyed ? 0 : super.hashCode();
    }
}