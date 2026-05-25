package top.kzre.negame.world.ecs;

import top.kzre.neframework.engine.GameWorld;
import java.util.List;
import java.util.Optional;

public interface WorldSystemManager {
    void registerSystem(GameSystem system);
    void unregisterSystem(GameSystem system);


    // ECS 组件操作（基于 ComponentKey）
    void addEcsComponent(String entityId, EcsComponent component);
    void removeEcsComponent(String entityId, ComponentKey<?> key);
    boolean hasEcsComponent(String entityId, ComponentKey<?> key);
    <T extends EcsComponent> Optional<T> getEcsComponent(String entityId, ComponentKey<T> key);

    // 按组件键组合查询实体 ID
    List<String> queryEcsEntities(ComponentKey<?>... keys);

    void removeEcsComponent(String entityId, Class<? extends EcsComponent> componentClass);
    boolean hasEcsComponent(String entityId, Class<? extends EcsComponent> componentClass);
    <T extends EcsComponent> Optional<T> getEcsComponent(String entityId, Class<T> componentClass);
    List<String> queryEcsEntities(Class<? extends EcsComponent>... componentClasses);
}