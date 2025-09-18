package icu.lyt0628.qs.api.dto;

import icu.lyt0628.physics.api.math.Vector2;


public record PlayerMoveReq(
        Vector2 moveDir,
        boolean dash
) {

}
