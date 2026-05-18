package top.kzre.negame.abstraction.combat.event;

import icu.lyt0628.physics.api.math.Vector3Impl;


/**
 * 受击事件，当受击发生时候发送
 */
public record HitEvent(
        String attackerId,
        String targetId,
        Vector3Impl hitDirection
) {
}
