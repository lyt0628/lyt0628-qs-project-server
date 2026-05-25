package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.negame.core.combat.CombatData;
import icu.lyt0628.negame.core.combat.Combater;
import icu.lyt0628.negame.core.combat.Heal;
import icu.lyt0628.qs.core.domain.GameEntity;
import icu.lyt0628.qs.core.domain.character.support.BehaviourModuleSpec;
import icu.lyt0628.qs.core.domain.util.ClientHolder;
import lombok.extern.slf4j.Slf4j;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.engine.GameObject;
import top.kzre.negame.game.combat.service.CombatService;

import java.util.Optional;

/**
 * 对自身 Hp 造成效果的道具，表现依靠行为模组进行表演，
 * 服务器的表演就只是简单的剥夺玩家行动而已
 */
@Slf4j
public class HealProp extends PropAdapter {
    private final BehaviourModuleSpec module;
    private final float hpRatio;
    private final float hpDelta;
    private final CombatService combatService;
    private final GameObject gameObject;

    public HealProp(PropModel model, BehaviourModuleSpec module, float hpRatio, float hpDelta, CombatService combatService, GameObject gameObject) {
        super(model);
        this.module = module;
        this.hpRatio = hpRatio;
        this.hpDelta = hpDelta;
        this.combatService = combatService;
        this.gameObject = gameObject;
        module.setContext(this);
    }


    @Override
    public boolean isValid() {
        return module.isValid();
    }

    @Override
    public void use() {
        module.action1();
    }

    public void applyEffect() {
        gameObject.findComponent(ClientHolder.class)
                .flatMap(clientHolder ->
                        gameObject.findComponent(GameEntity.class)
                                .flatMap(gameEntity ->
                                        gameObject.findComponent(Combater.class)
                                                .flatMap(combater -> {
                                                    Entity client = clientHolder.getClient();
                                                    String entityId = gameEntity.getEntityId();
                                                    CombatData combatData = combater.getCombatData();
                                                    if (combatData == null) {
                                                        return Optional.empty();
                                                    }
                                                    float value = combatData.maxHealth() * hpRatio + hpDelta;
                                                    if (value <= 0f) {
                                                        log.debug("HealProp: calculated heal value <= 0 for entity {}", entityId);
                                                        return Optional.empty();
                                                    }
                                                    combatService.takeHeal(client, entityId, new Heal(value))
                                                            .subscribe(
                                                                    null,
                                                                    error -> log.error("HealProp: takeHeal failed for entity {}", entityId, error)
                                                            );
                                                    return Optional.of(true); // 表示已执行
                                                })
                                )
                )
                .ifPresentOrElse(
                        executed -> {
                        }, // 操作成功，无需额外动作
                        () -> log.warn("HealProp: cannot apply effect, missing component(s) on {}", gameObject)
                );
    }

    @Override
    public void dispose() {
        module.dispose();
    }
}
