package icu.lyt0628.qs.core.domain.service.combat;

import icu.lyt0628.negame.core.combat.CombatData;
import icu.lyt0628.negame.core.combat.Combater;
import icu.lyt0628.negame.core.combat.Heal;
import top.kzre.neframework.engine.GameObject;


public interface CombaterAccessor {
    boolean isCombater(GameObject go);

    Combater getCombater(GameObject go);

    CombatData getCombatData(GameObject go);

    float getHealth(GameObject go);

    void takeHeal(GameObject go, Heal value);
}
