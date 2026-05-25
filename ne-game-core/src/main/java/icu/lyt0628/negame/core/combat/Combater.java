package icu.lyt0628.negame.core.combat;

/**
 * 只所以想要在这里应用 holder 模式，
 * 是希望 combater 作为核心数据保持简单的值类型.
 * 虽然直接对应实体类型了，不会还是比较习惯定义接口来约定
 */
public interface Combater {

    CombatDataModel getBaseCombatData();

    void setBaseCombatData(CombatDataModel CombatDataModel);

    CombatData getCombatData();

    void setCombatData(CombatData combatData);

    ;

    /**
     * 接受伤害
     */
    void takeDamage(Damage damage);

    void takeHeal(Heal heal);
}
