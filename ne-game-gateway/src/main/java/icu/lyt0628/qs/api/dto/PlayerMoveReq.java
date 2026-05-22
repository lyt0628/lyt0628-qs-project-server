package icu.lyt0628.qs.api.dto;

import icu.lyt0628.physics.api.math.Vector2Interface;


public record PlayerMoveReq(
        Vector2Interface moveDir,
        boolean dash
) {

}
