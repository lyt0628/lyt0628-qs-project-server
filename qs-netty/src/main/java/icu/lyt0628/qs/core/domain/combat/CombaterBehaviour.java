package icu.lyt0628.qs.core.domain.combat;

import icu.lyt0628.negame.core.combat.*;
import icu.lyt0628.qs.api.events.CombaterSyncEvent;
import icu.lyt0628.qs.core.domain.GameEntity;
import icu.lyt0628.qs.engine.GameObject;
import icu.lyt0628.qs.engine.ObjectBehaviourBase;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import top.kzre.negame.util.ClientEntityUtils;

import java.util.Optional;

@Slf4j
public class CombaterBehaviour extends ObjectBehaviourBase implements Combater {

    private GameObject go;
    private String entityId;

    @Override
    public void start() {
        go = getGameObject();
        GameEntity entity = go.requireComponent(GameEntity.class);
        entityId = entity.getEntityId();
    }

    public CombaterBehaviour(CombatDataModel snap) {
        if (snap == null) {
            throw new IllegalArgumentException("CombatDataSnapshot cannot be null");
        }
        this.baseCombatData = snap;
        this.combatData = snap.toCombatData();
    }

    @Getter
    private CombatDataModel baseCombatData;
    private CombatData combatData;

    @Override
    public void setBaseCombatData(CombatDataModel combatDataModel) {
        // 待实现
        baseCombatData = combatDataModel;
        combatData = baseCombatData.toCombatData();
    }

    @Override
    public CombatData getCombatData() {
        return combatData; // 构造保证非空
    }

    public void setCombatData(CombatData combatData) {
        CombatData old = this.combatData;
        this.combatData = combatData;


        // 向客户端同步数据（防御 go 可能尚未 start）
        Optional.ofNullable(go).ifPresent(g -> {
            var eventFacade = ClientEntityUtils.getEventFacade(g);
            Optional.ofNullable(eventFacade).ifPresent(facade -> {
                facade.send(CombaterSyncEvent.create(entityId, combatData)).subscribe();
            });
        });
    }


    @Override
    public void takeDamage(Damage damage) {
        Optional.ofNullable(damage).ifPresent(d -> {
            float newHealth = Math.max(0, combatData.health() - d.value());
            setCombatData(combatData.withHealth(newHealth));
        });
    }

    @Override
    public void takeHeal(Heal heal) {
        Optional.ofNullable(heal).ifPresent(h -> {
            float newHealth = Math.clamp(
                    combatData.health() + h.value(),
                    0,
                    combatData.maxHealth()
            );
            setCombatData(combatData.withHealth(newHealth));
        });
    }
}