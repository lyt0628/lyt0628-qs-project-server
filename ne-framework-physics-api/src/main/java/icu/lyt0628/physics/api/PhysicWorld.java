package icu.lyt0628.physics.api;

import icu.lyt0628.physics.api.collision.CollisionListener;
import icu.lyt0628.physics.api.collision.SceneQuery;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.rigid.RigidBody;
import icu.lyt0628.physics.api.rigid.RigidBodyDesc;

/**
 * 必须加入可视化Api，要不不好调
 */
public interface PhysicWorld {
    SceneQuery getScene();

    void update(float deltaTime);

    RigidBody createRigidBody(RigidBodyDesc desc);

    RigidBody createRigidBody(RigidBodyDesc desc, boolean autoAdd);

    void removeRigidBody(RigidBody rigidBody);

    void addRigidBody(RigidBody body);

    void setGravity(Vector3 gravity);

    void addCollisionListener(CollisionListener listener);

    void removeCollisionListener(CollisionListener listener);

    /**
     * 计算两个 Rigid 间的穿透, 穿透方向由 other 指向 self
     */
    ComputePenetrationResult computePenetration(RigidBody self, RigidBody other);
}
