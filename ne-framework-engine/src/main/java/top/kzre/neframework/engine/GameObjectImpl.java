package top.kzre.neframework.engine;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.function.Supplier;

/**
 * 游戏对象实现。
 * 每个 GameObject 拥有一个全局唯一的 id，以及可选的 name（默认与 id 相同）。
 */
@Getter
@Setter
@Accessors(chain = true)
public class GameObjectImpl implements GameObject {

    // ===================== 基础属性 =====================
    /** 全局唯一标识 */
    private final String id;
    /** 显示名称（默认等同于 id） */
    private final String name;
    /** 空间变换组件（必含） */
    private final Transform transform;
    /** 所属游戏世界 */
    private final GameWorld world;

    // ===================== 组件管理 =====================
    private final ConcurrentLinkedDeque<ObjectBehaviour> behaviours = new ConcurrentLinkedDeque<>();
    private boolean started;
    private boolean enabled;
    private boolean destroyed = false;

    /**
     * 构造一个游戏对象。
     * @param id        全局唯一ID
     * @param transform 空间变换组件
     * @param world     所属世界
     */
    public GameObjectImpl(String id, Transform transform, GameWorld world) {
        this.id = id;
        this.name = id;          // 默认显示名与 id 相同
        this.transform = transform;
        this.world = world;
        // 将 Transform 作为第一个组件加入，并设置关联
        behaviours.add(transform);
        transform.setGameObject(this);
    }

    // ===================== 组件查询与添加 =====================

    @Override
    public <T> boolean containsComponent(Class<T> clz) {
        return findComponent(clz).isPresent();
    }

    @Override
    public <T> T requireComponent(Class<T> clz) {
        return findComponent(clz)
                .orElseThrow(() -> new IllegalStateException("Component not found: " + clz.getName()));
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
                behaviours.add((ObjectBehaviour) component);
            } else {
                throw new IllegalArgumentException(
                        "Component must implement ObjectBehaviour, got: " + component.getClass().getName());
            }
            return component;
        }
    }

    @Override
    public List<ObjectBehaviour> getComponents() {
        return behaviours.stream().toList();
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> List<T> getComponents(Class<T> clz) {
        return behaviours.stream()
                .filter(c -> clz.isAssignableFrom(c.getClass()))
                .map(c -> (T) c)
                .toList();
    }

    // ===================== 生命周期 =====================

    @Override
    public void start() {
        started = true;
        enabled = true;
        for (ObjectBehaviour b : behaviours.toArray(new ObjectBehaviour[0])) {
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
        for (ObjectBehaviour behaviour : behaviours.toArray(new ObjectBehaviour[0])) {
            behaviour.onDestroy();
        }
        behaviours.clear();
        this.destroyed = true;
    }

    @Override
    public void destroy(ObjectBehaviour behaviour) {
        assert behaviour.getGameObject() == this;
        behaviour.onDestroy();
        behaviours.remove(behaviour);
    }

    @Override
    public void enable() {
        enabled = true;
        for (ObjectBehaviour b : behaviours.toArray(new ObjectBehaviour[0])) {
            if (enabled()) {
                b.enable();
            }
        }
    }

    @Override
    public void disable() {
        enabled = false;
        for (ObjectBehaviour b : behaviours.toArray(new ObjectBehaviour[0])) {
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

    // ===================== 辅助方法 =====================

    public boolean isDestroyed() {
        return destroyed;
    }

    @Override
    public boolean equals(Object obj) {
        if (this.destroyed) {
            return obj == null;
        }
        return this == obj;
    }

    @Override
    public int hashCode() {
        return destroyed ? 0 : super.hashCode();
    }
}