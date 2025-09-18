package icu.lyt0628.physics.jbullet;

import icu.lyt0628.physics.api.rigid.RigidBody;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Value;


@Value
@AllArgsConstructor
@EqualsAndHashCode
public class CollisionPair {
    RigidBody bodyA;
    RigidBody bodyB;
}
