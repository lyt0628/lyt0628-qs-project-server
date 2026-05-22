package top.kzre.negame.world.ecs;

import java.util.BitSet;

public interface ComponentTypeRegistry {
    /**
     * 注册一个组件键，为其分配全局唯一的位索引并初始化 {@link ComponentKey#maskBits()}。
     */
    <T extends EcsComponent> void register(ComponentKey<T> key);

    /**
     * 获取组件键对应的单一位掩码（只读）。
     */
    BitSet maskOf(ComponentKey<?> key);

    /**
     * 组合多个组件键的掩码，返回一个新的 {@link BitSet}（调用方拥有所有权，可修改）。
     */
    BitSet combineMasks(ComponentKey<?>... keys);

    /**
     * 根据组件类型 Class 获取已注册的 ComponentKey。
     */
    <T extends EcsComponent> ComponentKey<T> getKey(Class<T> componentClass);
}