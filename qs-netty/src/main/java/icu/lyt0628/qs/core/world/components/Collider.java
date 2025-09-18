package icu.lyt0628.qs.core.world.components;


import icu.lyt0628.physics.api.PhysicWorld;
import icu.lyt0628.physics.api.TransformImpl;
import icu.lyt0628.physics.api.collision.Collision;
import icu.lyt0628.physics.api.collision.CollisionListener;
import icu.lyt0628.physics.api.collision.shape.CollisionShapeModel;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.math.Vector3Impl;
import icu.lyt0628.physics.api.rigid.RigidBody;
import icu.lyt0628.physics.api.rigid.RigidBodyDescImpl;
import icu.lyt0628.qs.core.world.GameWorld;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * 碰撞体组件，引发碰撞体生命周期
 */
// 物理相关组件提供对 Collision 的碰撞感知
@Component
@Scope("prototype")
public abstract class Collider extends ObjectBehaviourBase {

    private final CollisionNotifier notifier = new CollisionNotifier();
    @Getter
    @Setter
    private int collisionGroup = 1;

    @Getter
    @Setter
    private int collisionMask = -1;

    @Getter
    private RigidBody rigidBody;

    /**
     * 模型的中心点偏移
     */
    public Vector3 getCenter(){
        return Vector3Impl.zero;
    }

    protected abstract CollisionShapeModel getShape();

    @Override
    public void start() {

        GameWorld world = getGameObject().getWorld();
        PhysicWorld physicWorld = world.getWorld();
        physicWorld.addCollisionListener(notifier);

        // TODO 多个collider 就合并为一个单独的collider

        // 启动时候向世界注册RigidBody

        CollisionShapeModel shape = getShape();
        RigidBodyDescImpl bodyDesc = new RigidBodyDescImpl(
                shape, new TransformImpl(),
                // 因为实际不参与移动控制,所以这行属性对于Collider都不太有用
                0f, 0f, 0f,
                getGameObject(),
                collisionGroup, collisionMask
        );

        rigidBody = physicWorld.createRigidBody(bodyDesc);
        var transform = getGameObject().getTransform();
        if(transform != null){ // Transform 组件是对外绝对的变换数据来源
            rigidBody.setTransform(new TransformImpl(transform.getPosition(), transform.getRotation()));
        }
    }

    @Override
    public void update() {
        var transform = getGameObject().getTransform();
        Vector3 center = getCenter();
        if(transform != null){ // 实时更新碰撞体位置
            rigidBody.setTransform(new TransformImpl(transform.getPosition().add(center),
                                                    transform.getRotation()));
        }
    }

    @Override
    public void onDestroy() {
        GameWorld world = getGameObject().getWorld();
        PhysicWorld physicWorld = world.getWorld();
        if(physicWorld != null){
            physicWorld.removeRigidBody(rigidBody);
            physicWorld.removeCollisionListener(notifier);
        }
    }

    public boolean isTrigger(){
        return rigidBody.isTrigger();
    }

    public void setTrigger(boolean b){
        rigidBody.setTrigger(b);
    }

    private class CollisionNotifier implements CollisionListener
    {
        @Override
        public void onCollisionEnter(Collision collision) {
            Collider.this.getGameObject().getComponentReactively()
                    .filter(c->c instanceof  CollisionListener)
                    .cast(CollisionListener.class)
                    .doOnNext(l->l.onCollisionEnter(collision))
                    .subscribe();
        }

        @Override
        public void onCollisionStay(Collision collision) {
            Collider.this.getGameObject().getComponentReactively()
                    .filter(c->c instanceof  CollisionListener)
                    .cast(CollisionListener.class)
                    .doOnNext(l->l.onCollisionStay(collision))
                    .subscribe();
        }

        @Override
        public void onCollisionExit(Collision collision) {
            Collider.this.getGameObject().getComponentReactively()
                    .filter(c->c instanceof  CollisionListener)
                    .cast(CollisionListener.class)
                    .doOnNext(l->l.onCollisionExit(collision))
                    .subscribe();
        }
    }


}
