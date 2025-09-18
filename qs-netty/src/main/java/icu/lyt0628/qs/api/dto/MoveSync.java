package icu.lyt0628.qs.api.dto;

import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;


public record MoveSync(
        Vector3 position,
        Quaternion rotation,
        Vector3 velocity,
        boolean jumping,
        boolean grounded
) {
}
