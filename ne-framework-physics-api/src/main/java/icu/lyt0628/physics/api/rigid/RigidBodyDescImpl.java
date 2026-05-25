package icu.lyt0628.physics.api.rigid;

import icu.lyt0628.physics.api.Transform;
import icu.lyt0628.physics.api.collision.shape.CollisionShapeModel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RigidBodyDescImpl implements RigidBodyDesc {
    private CollisionShapeModel shapeDesc;
    private Transform transform;
    private float mass;
    private float restitution;
    private float friction;
    private Object userData;
    private int collisionGroup;
    private int collisionMask;
}
