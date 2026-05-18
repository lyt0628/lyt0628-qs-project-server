package icu.lyt0628.negame.core.combat;


@FunctionalInterface
public interface DamageFunc {
    /**
     * 根据攻击者和被攻击者 的上下文，计算出伤害结果
     */
    Damage compute(CombaterContext attacker, CombaterContext attacked);

}
