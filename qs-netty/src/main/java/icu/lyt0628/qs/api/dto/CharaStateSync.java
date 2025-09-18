package icu.lyt0628.qs.api.dto;

import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;


public record CharaStateSync(
        Vector3 position,
        Vector3 velocity,
        Quaternion rotation,
        boolean isJumping,
        boolean isGrounded
) {
}
