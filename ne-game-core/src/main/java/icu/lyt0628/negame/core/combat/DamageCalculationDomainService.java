package icu.lyt0628.negame.core.combat;

/**
 * 领域服务：伤害计算。
 * 负责根据攻击者、防御者状态和伤害公式，计算并应用伤害，同时返回完整的结算结果。
 */
// 优化后的接口
public interface DamageCalculationDomainService {
    DamageCalculationResult applyDamage(Combater attacker, CombatEffectManager attackerEffects,
                                        Combater defender, CombatEffectManager defenderEffects,
                                        AttackContext context);
}