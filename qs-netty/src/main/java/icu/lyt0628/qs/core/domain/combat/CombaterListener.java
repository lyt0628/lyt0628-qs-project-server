package icu.lyt0628.qs.core.domain.combat;

import icu.lyt0628.negame.core.combat.CombatData;

public interface CombaterListener {
    void onCombaterStatusChanged(CombatData oldCombatData, CombatData newCombatData);
}
