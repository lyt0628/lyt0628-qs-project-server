package top.kzre.negame.world.ecs;

import java.util.BitSet;

/**
 * 全局唯一的组件键，携带一个只有一位为 {@code true} 的 {@link BitSet}，
 * 该位由 {@link ComponentTypeRegistry} 在注册时分配。
 * <p>
 * 外部应通过静态常量引用此键，例如：
 * <pre>
 * public static final ComponentKey<PlayerInputComponent> PLAYER_INPUT =
 *     ComponentKey.valueOf("player_input", PlayerInputComponent.class);
 * </pre>
 */
public final class ComponentKey<T extends EcsComponent> {
    private final String name;
    private final Class<T> componentClass;
    private volatile BitSet maskBits;   // 只有一位被设置，由注册器填充

    private ComponentKey(String name, Class<T> componentClass) {
        this.name = name;
        this.componentClass = componentClass;
    }

    public static <T extends EcsComponent> ComponentKey<T> valueOf(String name, Class<T> componentClass) {
        return new ComponentKey<>(name, componentClass);
    }

    public String name() {
        return name;
    }

    public Class<T> componentClass() {
        return componentClass;
    }

    // 由 ComponentTypeRegistry 调用，分配位索引并创建 BitSet
    void setMaskBits(BitSet maskBits) {
        this.maskBits = maskBits;
    }

    public BitSet maskBits() {
        return (BitSet) maskBits.clone();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ComponentKey<?> that)) return false;
        return name.equals(that.name) && componentClass.equals(that.componentClass);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    @Override
    public String toString() {
        return "ComponentKey(" + name + ")";
    }
}