package icu.lyt0628.qs.core.domain.combat;

import icu.lyt0628.negame.core.combat.CombatData;
import icu.lyt0628.negame.core.combat.CombatEffect;
import icu.lyt0628.negame.core.combat.Combater;
import icu.lyt0628.negame.core.combat.CombaterContext;

import java.util.Collection;


public record CombaterContextImpl(
        Combater combater,
        Collection<CombatEffect> combatEffects
) implements CombaterContext {
    @Override
    public CombatData getCombatData() {
        return combater.getCombatData();
    }

}
