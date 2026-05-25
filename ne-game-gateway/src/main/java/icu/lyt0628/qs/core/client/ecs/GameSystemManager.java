package icu.lyt0628.qs.core.client.ecs;


import java.util.List;
import java.util.function.Supplier;

public interface GameSystemManager {
    void registerSystem(GameSystem system);

    void unregisterSystem(GameSystem system);

    boolean existEntity(String entity);

    void createEntity(String entityId);

    void registerComponent(Class<? extends GameComponent> clazz);

    void addComponent(String entityId, GameComponent gameComponent);

    boolean hasComponent(String entityId, Class<?> requiredType);

    <T> T getComponent(String entityId, Class<T> requiredType);

    List<String> query(Class<?> requiredTye);


    List<String> queryAll(Class<?>... requiredTypes);


    /**
     * 获取实体的指定组件，如果不存在则创建并添加。
     *
     * @param entityId       实体ID
     * @param componentClass 组件类型
     * @param creator        用于创建组件实例的工厂
     * @param <T>            组件类型
     * @return 已存在的组件或新创建的组件
     */
    default <T extends GameComponent> T getOrAddComponent(String entityId, Class<T> componentClass, Supplier<T> creator) {
        if (hasComponent(entityId, componentClass)) {
            return getComponent(entityId, componentClass);
        } else {
            T component = creator.get();
            addComponent(entityId, component);
            return component;
        }
    }

    void destroyEntity(String entityId);
}