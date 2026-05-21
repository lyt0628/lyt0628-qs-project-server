package icu.lyt0628.qs.core.domain.service.combat;

import icu.lyt0628.negame.core.combat.*;
import icu.lyt0628.qs.core.domain.combat.CombaterContextImpl;
import org.springframework.stereotype.Service;

@Service
public class DamageCalculationDomainServiceImpl implements DamageCalculationDomainService {

    private static final float CRITICAL_DAMAGE_MULTIPLIER = 1.5f;  // 暂时写死

    @Override
    public DamageCalculationResult applyDamage(
            Combater attacker,
            CombatEffectManager attackerEffects,
            Combater defender,
            CombatEffectManager defenderEffects,
            AttackContext context
    ) {
        // 1. 计算基础伤害（由技能脚本提供）
        CombaterContextImpl attackerCtx = new CombaterContextImpl(attacker, attackerEffects.getAllEffects());
        CombaterContextImpl defenderCtx = new CombaterContextImpl(defender, defenderEffects.getAllEffects());
        Damage baseDamage = context.damageFunc().compute(attackerCtx, defenderCtx);
        float damageValue = baseDamage.value();

        // 2. 暴击判定
        boolean isCritical = false;
        CombatData attackerData = attacker.getCombatData();
        if (attackerData != null) {
            float critRate = Math.max(0, Math.min(1, attackerData.criticalRate())); // 钳制到 [0, 1]
            if (Math.random() < critRate) {
                damageValue *= CRITICAL_DAMAGE_MULTIPLIER;
                isCritical = true;
            }
        }

        // 3. 保证最低伤害
        damageValue = Math.max(1, damageValue);

        // 4. 应用伤害
        Damage finalDamage = new Damage(damageValue); // 如果需要携带暴击标记，可扩展 Damage 类
        defender.takeDamage(finalDamage);

        // 5. 判断是否死亡
        CombatData defenderData = defender.getCombatData();
        boolean killed = defenderData != null && defenderData.health() <= 0;

        var damageType = DamageType.CRITICAL;
        // 6. 返回结果
        return new DamageCalculationResult((int) damageValue, damageType , isCritical, killed);
    }
}
