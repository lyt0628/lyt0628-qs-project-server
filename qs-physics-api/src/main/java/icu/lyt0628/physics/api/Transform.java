package icu.lyt0628.physics.api;

import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;

public interface Transform {
    Vector3 getPosition();
    Transform withPosition(Vector3 position);
    Quaternion getRotation();
    Transform withRotation(Quaternion rotation);
}
