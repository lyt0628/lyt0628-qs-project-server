package icu.lyt0628.physics.api.collision;

import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.rigid.RigidBody;

public interface Collision {
    RigidBody getBodyA();

    RigidBody getBodyB();

    Vector3 getContactPoint();

    Vector3 getContactNormal();

    float getPenetrationDepth();
}
