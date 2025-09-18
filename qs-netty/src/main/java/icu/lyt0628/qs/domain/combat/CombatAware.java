package icu.lyt0628.qs.domain.combat;

/**
 * 由系统负责通知，实体以及其他决定的地方实现这个接口接受回调
 * 通知战斗者的一级状态
 * 相对于 Listener, Aware 的距离更近，维护起来更简单
 * 复杂度也是有限度的，能不用监听者就不用，
 * 生命周期不一致的接听者很难维护的
 */
public interface CombatAware {

    /**
     * 受击回调
     */
    void onCombaterHurt(CombaterContext context);

    /**
     * 死亡回调
     */
    void onCombaterDead();
}
