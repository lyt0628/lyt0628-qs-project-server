package top.kzre.neframework.engine;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.function.Supplier;

/**
 * 游戏对象实现。
 * 每个 GameObject 拥有一个全局唯一的 id，以及可选的 name（默认与 id 相同）。
 * 支持防重入保护，避免组件重复添加、重复启动/销毁等问题。
 */
@Getter
@Setter
@Accessors(chain = true)
@Slf4j
public class GameObjectImpl implements GameObject {

    // ===================== 基础属性 =====================
    /**
     * 全局唯一标识
     */
    private final String id;
    /**
     * 显示名称（默认等同于 id）
     */
    private final String name;
    /**
     * 空间变换组件（必含）
     */
    private final Transform transform;
    /**
     * 所属游戏世界
     */
    private final GameWorld world;

    // ===================== 组件管理 =====================
    private final ConcurrentLinkedDeque<ObjectBehaviour> behaviours = new ConcurrentLinkedDeque<>();
    private volatile boolean started;
    private volatile boolean enabled;
    private volatile boolean destroyed = false;

    /**
     * 构造一个游戏对象。
     *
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
        if (objectBehaviour == null) {
            throw new IllegalArgumentException("Component cannot be null");
        }
        // 防重入：检查是否已存在相同类型的组件
        if (findComponent(objectBehaviour.getClass()).isPresent()) {
            log.warn("GameObject {} already has a component of type {}, ignoring duplicate add",
                    id, objectBehaviour.getClass().getSimpleName());
            return;
        }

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
            switch (component) {
                case null -> throw new IllegalArgumentException("Creator returned null component");
                case ObjectBehaviourBase behaviour -> {
                    behaviours.add(behaviour);
                    behaviour.setGameObject(this);
                    if (started) {
                        behaviour.start();
                        if (enabled) {
                            behaviour.enable();
                        }
                    }
                }
                case ObjectBehaviour objectBehaviour -> behaviours.add(objectBehaviour);
                default -> throw new IllegalArgumentException(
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

    // ===================== 生命周期（防重入） =====================

    @Override
    public void start() {
        if (started) {
            log.warn("GameObject {} already started, skipping duplicate start", id);
            return;
        }
        started = true;
        enabled = true;
        for (ObjectBehaviour b : behaviours.toArray(new ObjectBehaviour[0])) {
            b.start();
        }
        // 启动后自动 enable（已在构造函数中设置，但确保逻辑完整）
        if (enabled) {
            enableComponents();
        }
    }

    @Override
    public void destroy() {
        if (destroyed) {
            log.warn("GameObject {} already destroyed, skipping duplicate destroy", id);
            return;
        }
        if (enabled) {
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
        if (behaviour == null) return;
        assert behaviour.getGameObject() == this;
        behaviour.onDestroy();
        behaviours.remove(behaviour);
    }

    @Override
    public void enable() {
        if (enabled) {
            log.warn("GameObject {} already enabled, skipping duplicate enable", id);
            return;
        }
        enabled = true;
        enableComponents();
    }

    @Override
    public void disable() {
        if (!enabled) {
            log.warn("GameObject {} already disabled, skipping duplicate disable", id);
            return;
        }
        enabled = false;
        for (ObjectBehaviour b : behaviours.toArray(new ObjectBehaviour[0])) {
            b.disable();
        }
    }

    private void enableComponents() {
        for (ObjectBehaviour b : behaviours.toArray(new ObjectBehaviour[0])) {
            if (enabled) {
                b.enable();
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

    @Override
    public boolean isDestroyed() {
        return destroyed;
    }

    @Override
    public boolean equals(Object obj) {
        if (this.destroyed) {
            return obj == null;
        }
        if (obj.getClass() != getClass()) {
            return false;
        }
        return this == obj;
    }

    @Override
    public int hashCode() {
        return destroyed ? 0 : super.hashCode();
    }
}