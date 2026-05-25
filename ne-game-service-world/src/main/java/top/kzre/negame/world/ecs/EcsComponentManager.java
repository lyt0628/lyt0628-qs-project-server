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

    // ===================== 基于 Class 的便捷方法（新增） =====================

    /**
     * 移除指定类型的组件（通过 Class 自动查找 ComponentKey）。
     * 若该类型未注册，此操作无效果。
     */
    void removeEcsComponent(String entityId, Class<? extends EcsComponent> componentClass);

    /**
     * 检查实体是否拥有指定类型的组件（通过 Class）。
     * 若该类型未注册，返回 false。
     */
    boolean hasEcsComponent(String entityId, Class<? extends EcsComponent> componentClass);

    /**
     * 获取指定类型的组件（通过 Class）。
     * 若实体无此组件或类型未注册，返回 Optional.empty()。
     */
    <T extends EcsComponent> Optional<T> getEcsComponent(String entityId, Class<T> componentClass);

    /**
     * 查询同时拥有所有指定组件类型（Class）的实体 ID 列表。
     * 任何类型未注册时返回空列表。
     */
    List<String> queryEntities(Class<? extends EcsComponent>... componentClasses);
}