package icu.lyt0628.qs.core.domain.item;

/**
 * 通过的技能过程标记，但具体技能怎么用还是看各自实现
 * 具体的状态我们以服务器为准，忽略延迟， 来获取服务器的一致性
 * <p>
 * 显然这个也属于 Api 层次
 */
public enum UseWeaponSkillStage {
    /**
     * 触发，触发技能或是触发阶段
     */
    TRIGGER,
    /**
     * 数据提交阶段，不会引起阶段改变
     */
    COMMIT,
}
