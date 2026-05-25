package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.core.domain.character.support.BehaviourModuleProvider;
import icu.lyt0628.qs.core.domain.character.support.BehaviourModuleSpec;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import top.kzre.neframework.engine.GameObject;
import top.kzre.negame.game.combat.service.CombatService;

@Component
public class HPEffectPropFactory implements PropFactory {
    private final CombatService combatService;

    public HPEffectPropFactory(CombatService combatService) {
        this.combatService = combatService;
    }

    @Override
    public Mono<Prop> getProp(PropFactoryContext context) {
        return Mono.defer(() -> {
            GameObject go = context.getGameObject();
            BehaviourModuleProvider moduleProvider = go.requireComponent(BehaviourModuleProvider.class);
            BehaviourModuleSpec module = moduleProvider.getBehaviourModule(context.getModule());

            PropModel model = context.getModel();
            HpEffectPropData data = model.getHpEffectPropData();

            return Mono.just(new HealProp(model, module, data.getHpRatio(), data.getHpDelta(), combatService, go));
        });
    }
}
