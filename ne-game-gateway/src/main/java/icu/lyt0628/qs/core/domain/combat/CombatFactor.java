package icu.lyt0628.qs.core.domain.combat;

/**
 * 对攻击方产生影响的因素.
 * 有两种影响因素，一种是对基础数值产生影响
 * 就是 Combater 的属性，
 * 一种是对伤害形式产生影响，比方说 烧伤无效
 * <p>
 * 这个由服务封装放弃这个接口
 */
public interface CombatFactor {
    float getAttackPower();

    float getAttackPercent();

    float getMagicPower();

    float getMagicPercent();

    float getDefensePercent();

    float getMagicDefensePercent();

    float getCriticalRate();
}
