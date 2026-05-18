package top.kzre.negame.abstraction.combat.event;

import icu.lyt0628.negame.core.combat.AttackContext;
import lombok.Value;

import java.util.List;

/**
 * 攻击事件，当攻击发生时候发布
 */
public record AttackEvent(
        String attackerId,
        List<String> attackedIds,
        AttackContext attackContext
) {
}
