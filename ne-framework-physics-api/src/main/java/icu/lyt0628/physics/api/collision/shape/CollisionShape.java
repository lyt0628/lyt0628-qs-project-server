package icu.lyt0628.physics.api.collision.shape;

import icu.lyt0628.physics.api.math.Vector3;

public interface CollisionShape {
    CollisionShapeModel getShapeDesc();

    void setLocalScale(Vector3 scale);
}