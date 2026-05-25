package icu.lyt0628.physics.api.collision;

import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.rigid.RigidBody;

/**
 * 射线检测的结果
 */
public interface RaycastResult {
    boolean isHit();

    RigidBody getRigidBody();

    Vector3 getPoint();

    Vector3 getNormal();
}
