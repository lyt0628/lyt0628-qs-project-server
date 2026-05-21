package top.kzre.neframework.engine;

import icu.lyt0628.physics.api.PhysicWorld;
import icu.lyt0628.physics.api.TransformImpl;
import icu.lyt0628.physics.api.collision.Collision;
import icu.lyt0628.physics.api.collision.CollisionListener;
import icu.lyt0628.physics.api.collision.shape.CollisionShapeModel;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.math.Vector3Impl;
import icu.lyt0628.physics.api.rigid.RigidBody;
import icu.lyt0628.physics.api.rigid.RigidBodyDescImpl;
import lombok.Getter;
import lombok.Setter;

public abstract class Collider extends ObjectBehaviourBase {

    private final CollisionNotifier notifier = new CollisionNotifier();
    @Getter @Setter
    private int collisionGroup = 1;
    @Getter @Setter
    private int collisionMask = -1;
    @Getter
    private RigidBody rigidBody;

    public Vector3 getCenter() {
        return Vector3Impl.zero;
    }

    protected abstract CollisionShapeModel getShape();

    @Override
    public void start() {
        GameWorld world = getGameObject().getWorld();
        PhysicWorld physicWorld = world.getWorld();
        physicWorld.addCollisionListener(notifier);

        CollisionShapeModel shape = getShape();
        RigidBodyDescImpl bodyDesc = new RigidBodyDescImpl(
                shape, new TransformImpl(),
                0f, 0f, 0f,
                getGameObject(),
                collisionGroup, collisionMask
        );
        rigidBody = physicWorld.createRigidBody(bodyDesc);
        var transform = getGameObject().getTransform();
        if (transform != null) {
            rigidBody.setTransform(new TransformImpl(transform.getPosition(), transform.getRotation(), transform.getScale()));
        }
    }

    @Override
    public void update() {
        var transform = getGameObject().getTransform();
        Vector3 center = getCenter();
        if (transform != null) {
            rigidBody.setTransform(new TransformImpl(transform.getPosition().add(center), transform.getRotation(), transform.getScale()));
        }
    }

    @Override
    public void onDestroy() {
        GameWorld world = getGameObject().getWorld();
        PhysicWorld physicWorld = world.getWorld();
        if (physicWorld != null) {
            physicWorld.removeRigidBody(rigidBody);
            physicWorld.removeCollisionListener(notifier);
        }
    }

    public boolean isTrigger() {
        return rigidBody.isTrigger();
    }

    public void setTrigger(boolean b) {
        rigidBody.setTrigger(b);
    }

    // 将碰撞事件同步分发给 GameObject 上所有实现了 CollisionListener 的组件
    private class CollisionNotifier implements CollisionListener {
        @Override
        public void onCollisionEnter(Collision collision) {
            for (var comp : getGameObject().getComponents()) {
                if (comp instanceof CollisionListener) {
                    ((CollisionListener) comp).onCollisionEnter(collision);
                }
            }
        }

        @Override
        public void onCollisionStay(Collision collision) {
            for (var comp : getGameObject().getComponents()) {
                if (comp instanceof CollisionListener) {
                    ((CollisionListener) comp).onCollisionStay(collision);
                }
            }
        }

        @Override
        public void onCollisionExit(Collision collision) {
            for (var comp : getGameObject().getComponents()) {
                if (comp instanceof CollisionListener) {
                    ((CollisionListener) comp).onCollisionExit(collision);
                }
            }
        }
    }
}