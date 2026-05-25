package icu.lyt0628.physics.jbullet;

import com.bulletphysics.collision.dispatch.CollisionFlags;
import icu.lyt0628.physics.api.Transform;
import icu.lyt0628.physics.api.rigid.RigidBody;


public class JBulletRigidBody implements RigidBody {
    private final com.bulletphysics.dynamics.RigidBody internal;

    public JBulletRigidBody(com.bulletphysics.dynamics.RigidBody internal) {
        this.internal = internal;
    }

    public com.bulletphysics.dynamics.RigidBody getInternal() {
        return internal;
    }

    @Override
    public Transform getTransform() {
        com.bulletphysics.linearmath.Transform worldTransform = internal.getWorldTransform(new com.bulletphysics.linearmath.Transform());


        return JBulletUtils.convert(worldTransform);
    }

    @Override
    public void setTransform(Transform transform) {
        if (internal.isKinematicObject()) {
            internal.setWorldTransform(JBulletUtils.convert(transform));
        } else {
            internal.proceedToTransform(JBulletUtils.convert(transform));
            internal.activate();
        }
    }

    @Override
    public Object getUserData() {
        return internal.getUserPointer();
    }

    @Override
    public boolean isKinematic() {
        return internal.isKinematicObject();
    }

    @Override
    public void setKinematic(boolean b) {
        if (b) {
            internal.setCollisionFlags(internal.getCollisionFlags() | CollisionFlags.KINEMATIC_OBJECT);
        } else {
            internal.setCollisionFlags(internal.getCollisionFlags() & ~CollisionFlags.KINEMATIC_OBJECT);
        }

    }

    @Override
    public boolean isTrigger() {
        return internal.hasContactResponse();
    }

    @Override
    public void setTrigger(boolean b) {
        if (b) {
            internal.setCollisionFlags(internal.getCollisionFlags() | CollisionFlags.NO_CONTACT_RESPONSE);
        } else {
            internal.setCollisionFlags(internal.getCollisionFlags() & ~CollisionFlags.NO_CONTACT_RESPONSE);
        }
    }

    @Override
    public boolean isStatic() {
        return internal.isStaticObject();
    }

    @Override
    public void setStatic(boolean b) {
        if (b) {
            internal.setCollisionFlags(internal.getCollisionFlags() | CollisionFlags.STATIC_OBJECT);
        } else {
            internal.setCollisionFlags(internal.getCollisionFlags() & ~CollisionFlags.STATIC_OBJECT);
        }
    }


}
