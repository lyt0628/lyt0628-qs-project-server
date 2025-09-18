package icu.lyt0628.qs.domain.combat;


/**
 * 战斗属性效果， 对于domain 中的定义，即包含model 也包含状态
 */
public interface CombatEffect {
    /**
     * 获取特效Id，主要不是特效实例的 uuid，实例 uuid 由添加者自己维护
     */
    float getEffectId();
    /**
     * 是否长久存在
     */
    boolean getResident();

    /**
     * 获取持续时间
     */
    float getLife();

    /**
     * 状态 Effect 被添加上去的时间
     */
    float getAttachedTime();

    float setAttachedTime();



}
