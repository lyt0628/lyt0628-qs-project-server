package icu.lyt0628.qs.core.domain.combat;


import icu.lyt0628.negame.core.combat.AttackContext;
import icu.lyt0628.negame.core.combat.DamageFunc;
import icu.lyt0628.negame.core.combat.DamageType;

public record SimpleAttackContext(DamageFunc damageFunc, DamageType damageType)
        implements AttackContext {

    public SimpleAttackContext(DamageFunc damageFunc) {
        this(damageFunc, DamageType.NORMAL);
    }
}