package icu.lyt0628.qs.domain.combat;

import java.util.Collection;

public interface CombatEffectHolder {
    Collection<CombatEffect> getAllEffects();
    void addEffect(String uuid, CombatEffect effect);
    CombatEffect getEffectByUUID(String uuid);
    void removeEffectByUUID(String uuid);

}
