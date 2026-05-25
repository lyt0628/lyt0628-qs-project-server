package icu.lyt0628.qs.core.domain.combat;

import icu.lyt0628.negame.core.combat.CombatData;

import java.util.LinkedList;
import java.util.List;

public class CompositeCombatListener implements CombaterListener {
    private final List<CombaterListener> listeners = new LinkedList<>();

    public void register(CombaterListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void unregister(CombaterListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    @Override
    public void onCombaterStatusChanged(CombatData oldCombatData, CombatData newCombatData) {
        listeners.forEach(listener -> listener.onCombaterStatusChanged(oldCombatData, newCombatData));
    }
}