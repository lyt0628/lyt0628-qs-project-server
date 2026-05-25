package icu.lyt0628.physics.api.rigid;

import icu.lyt0628.physics.api.Transform;
import icu.lyt0628.physics.api.collision.shape.CollisionShapeModel;

public interface RigidBodyDesc {
    CollisionShapeModel getShapeDesc();

    Transform getTransform();

    float getMass();

    float getRestitution();

    float getFriction();

    Object getUserData();

    int getCollisionGroup();

    int getCollisionMask();
}
