package icu.lyt0628.negame.core.combat;



public interface AttackContext {

    /**
     * 伤害计算函数。
     * 攻击时由调用方提供，可根据攻击者、目标上下文及技能配置任意计算。
     */
    DamageFunc damageFunc();
}
