package top.kzre.negame.world.ecs;

/**
 * ECS 组件标记接口，所有 ECS 组件必须实现。
 * 与引擎层的 ObjectBehaviour 完全分离。
 */
public interface EcsComponent {
    default Class<? extends EcsComponent> getType() {
        return this.getClass();
    }
}