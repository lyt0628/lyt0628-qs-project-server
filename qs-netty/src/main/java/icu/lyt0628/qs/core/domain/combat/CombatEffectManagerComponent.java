package icu.lyt0628.qs.core.domain.combat;

import icu.lyt0628.negame.core.combat.CombatEffect;
import icu.lyt0628.negame.core.combat.CombatEffectManager;
import icu.lyt0628.qs.core.client.ecs.GameComponent;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Component
@Scope("prototype")
public class CombatEffectManagerComponent implements CombatEffectManager, GameComponent {
    // 实例ID -> 效果对象
    private final Map<String, CombatEffect> effects = new HashMap<>();

    public void addEffect(CombatEffect effect) {
        effects.put(effect.getId(), effect);
        effect.onApply();
    }

    public CombatEffect removeEffect(String instanceId) {
        return effects.remove(instanceId);
    }

    public CombatEffect getEffect(String instanceId) {
        return effects.get(instanceId);
    }

    public Collection<CombatEffect> getAllEffects() {
        return effects.values();
    }

    public boolean hasEffect(String instanceId) {
        return effects.containsKey(instanceId);
    }
}