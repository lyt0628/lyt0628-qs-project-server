package icu.lyt0628.physics.api;

import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector2;
import icu.lyt0628.physics.api.math.Vector3;

public interface PhysicsDomainFactory {
    PhysicWorld createWorld();
}
