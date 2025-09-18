package icu.lyt0628.qs.domain.combat;

import java.util.LinkedList;
import java.util.List;

public class CompositeCombatListener implements CombaterListener{
    private final List<CombaterListener> listeners = new LinkedList<>();
    public void register(CombaterListener listener){
        if(listener != null){
            listeners.add(listener);
        }
    }

    public void unregister(CombaterListener listener){
        if(listener !=null){
            listeners.remove(listener);
        }
    }

    @Override
    public void onCombaterStatusChanged(Combater oldCombater, Combater newCombater) {
        listeners.forEach(listener -> listener.onCombaterStatusChanged(oldCombater, newCombater));
    }
}
