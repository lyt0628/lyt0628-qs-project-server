package icu.lyt0628.physics.api.collision;

import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.rigid.RigidBody;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Value;

@Value
@AllArgsConstructor
public class CollisionImpl implements Collision{
    RigidBody bodyA;
    RigidBody bodyB;
    Vector3 contactPoint;
    Vector3 contactNormal;
    float penetrationDepth;
}