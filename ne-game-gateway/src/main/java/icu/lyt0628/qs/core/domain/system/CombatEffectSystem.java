package icu.lyt0628.qs.core.domain.system;

import icu.lyt0628.negame.core.combat.CombatEffect;
import icu.lyt0628.qs.core.client.ecs.GameSystemBase;
import icu.lyt0628.qs.core.client.ecs.GameSystemManager;
import icu.lyt0628.qs.core.domain.combat.CombatEffectManagerComponent;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@Scope("prototype")
public class CombatEffectSystem extends GameSystemBase {

    @Override
    public void init(GameSystemManager manager) {
        super.init(manager);
        // 确保组件类型已注册（通常由外部注册，这里仅作提醒）
        // manager.registerComponent(CombatEffectManagerComponent.class);
    }

    @Override
    public void update(float deltaTime) {
        // 查询所有拥有 CombatEffectManagerComponent 的实体
        List<String> entities = manager.query(CombatEffectManagerComponent.class);
        for (String entityId : entities) {
            CombatEffectManagerComponent effectMgr = manager.getComponent(entityId, CombatEffectManagerComponent.class);
            if (effectMgr == null) continue;

            // 遍历效果（使用迭代器安全删除）
            for (CombatEffect effect : effectMgr.getAllEffects()) {
                if (effect.isPermanent()) continue;

                float remaining = effect.getRemainingTime() - deltaTime;
                if (remaining <= 0f) {
                    // 效果过期，移除
                    CombatEffect removedEffect = effectMgr.removeEffect(effect.getId());
                    if (removedEffect != null) {
                        removedEffect.onRemove(entityId);
                    }
                } else {
                    effect.setRemainingTime(remaining);
                    // 可选：每帧调用 onUpdate（如持续伤害）
                    effect.onUpdate(entityId, deltaTime);
                }
            }
        }
    }
}