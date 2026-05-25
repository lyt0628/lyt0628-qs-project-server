package icu.lyt0628.physics.api.rigid;

import icu.lyt0628.physics.api.Transform;

public interface RigidBody {
    Transform getTransform();

    void setTransform(Transform transform);

    Object getUserData();

    boolean isKinematic();

    void setKinematic(boolean b);

    boolean isTrigger();

    void setTrigger(boolean b);

    boolean isStatic();

    void setStatic(boolean b);
}
