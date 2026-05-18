package top.kzre.negame.abstraction.combat.event;

import icu.lyt0628.negame.core.combat.DamageCalculationResult;
import lombok.Value;

/**
 * 伤害事件，当伤害确实发生时候发送
 */
public record DamageEvent(
        String attackerId,
        String targetId,
        DamageCalculationResult detail
) {
}
