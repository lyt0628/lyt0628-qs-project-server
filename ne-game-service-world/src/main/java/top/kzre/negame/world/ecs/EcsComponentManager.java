package top.kzre.negame.world.ecs;

import top.kzre.negame.world.ecs.ComponentKey;
import top.kzre.negame.world.ecs.EcsComponent;

import java.util.List;
import java.util.Optional;

public interface EcsComponentManager {
    /** 添加组件（自动从实例获取 ComponentKey） */
    void addEcsComponent(String entityId, EcsComponent component);

    /** 移除指定类型的组件 */
    void removeEcsComponent(String entityId, ComponentKey<?> key);

    /** 检查是否拥有指定类型的组件 */
    boolean hasEcsComponent(String entityId, ComponentKey<?> key);

    /** 获取指定类型的组件，若无返回 Optional.empty() */
    <T extends EcsComponent> Optional<T> getEcsComponent(String entityId, ComponentKey<T> key);

    /** 查询同时拥有所有指定组件键的实体 ID 列表 */
    List<String> queryEntities(ComponentKey<?>... keys);
}