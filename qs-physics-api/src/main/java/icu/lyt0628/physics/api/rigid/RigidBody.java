package icu.lyt0628.physics.api.rigid;

import icu.lyt0628.physics.api.Transform;
import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;

public interface RigidBody {
    Transform getTransform();
    void setTransform(Transform transform);
    Object getUserData();
    boolean isKinematic();
    void setKinematic(boolean b);
    boolean isTrigger();
    void setTrigger(boolean b);
    boolean isStatic();
    void  setStatic(boolean b);
}
