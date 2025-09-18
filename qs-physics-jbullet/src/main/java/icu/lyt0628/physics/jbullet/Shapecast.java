package icu.lyt0628.physics.jbullet;

import com.bulletphysics.collision.dispatch.CollisionWorld;

import javax.vecmath.Vector3f;

public class Shapecast extends CollisionWorld.ClosestConvexResultCallback {
    public Shapecast(Vector3f convexFromWorld, Vector3f convexToWorld) {
        super(convexFromWorld, convexToWorld);
    }
}
