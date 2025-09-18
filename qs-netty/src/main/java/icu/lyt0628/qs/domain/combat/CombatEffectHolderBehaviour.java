package icu.lyt0628.qs.domain.combat;

import icu.lyt0628.qs.core.world.components.ObjectBehaviourBase;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashMap;

/**
 * 战斗效果组件, ECS 模式，维持 战斗效果状态
 */
@Component
public class CombatEffectHolderBehaviour extends ObjectBehaviourBase
    implements CombatEffectHolder {

    private final HashMap<String, CombatEffect> effects = new HashMap<>();

    @Override
    public Collection<CombatEffect> getAllEffects() {
        return effects.values();
    }

    @Override
    public void addEffect(String uuid, CombatEffect effect) {
        effects.put(uuid, effect);
    }

    @Override
    public CombatEffect getEffectByUUID(String uuid) {
        return effects.get(uuid);
    }

    @Override
    public void removeEffectByUUID(String uuid) {
        effects.remove(uuid);
    }
}
