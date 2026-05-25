package icu.lyt0628.qs.core.domain.service.combat;

import icu.lyt0628.negame.core.combat.CombatData;
import icu.lyt0628.negame.core.combat.Combater;
import icu.lyt0628.negame.core.combat.Heal;
import org.springframework.stereotype.Service;
import top.kzre.neframework.engine.GameObject;

@Service
public class CombaterAccessorImpl implements CombaterAccessor {
    @Override
    public boolean isCombater(GameObject go) {
        return go.containsComponent(Combater.class);
    }

    @Override
    public Combater getCombater(GameObject go) {
        Combater combater = go.requireComponent(Combater.class);
        if (combater == null) {
            throw new IllegalArgumentException();
        }
        return combater;
    }

    @Override
    public CombatData getCombatData(GameObject go) {
        Combater combater = getCombater(go);
        return combater.getCombatData();
    }

    @Override
    public float getHealth(GameObject go) {

        return getCombatData(go).health();
    }

    @Override
    public void takeHeal(GameObject go, Heal heal) {
        Combater combater = getCombater(go);
        combater.takeHeal(heal);
    }
}
