package icu.lyt0628.physics.api;

import icu.lyt0628.physics.api.math.Vector3;

public interface ComputePenetrationResult {
    boolean isPenetration();

    Vector3 getDirection();

    float getDistance();
}
