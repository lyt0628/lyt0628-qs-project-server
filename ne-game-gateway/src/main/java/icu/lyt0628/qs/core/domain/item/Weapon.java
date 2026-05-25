package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.model.item.WeaponType;

/**
 * 现阶段，我们伤害检测的策略是由客户端主导，向上汇报受到攻击的对象
 * 不过在服务器，是由 ECS 的 S 完成的交互，因此只要完全的暴露出数值就好
 * 考虑到后续拓展，这里还是将 Model 和 Domain 分开表示
 * <p>
 * 来考虑武器设计成什么样子,
 * 伤害计算系统和 武器是 依赖的关系
 * <p>
 * 武器依赖于伤害系统，也就是说武器 实现了伤害系统的接口
 * 防具也是同理
 * 武器是一种战斗因素
 * 先简化设计
 */
public interface Weapon extends Item {
    /**
     * 我们要明确区分武器类型吗，还是需要的不过要比较细节
     */
    WeaponType getWeaponType();


    /**
     * 装备武器，会执行检查，比如说是否在地面上
     */
    boolean equip();


    void unequip();

    /**
     * 使用武器的轻攻击技能.
     */
    void lightAttack(WeaponSkillContext context);

    /**
     * 武器实例的id
     */
    String getId();

    /**
     * 武器类型的id
     */
    String getClassId();

    // 武器的属性
    int getLevel();

    /**
     * 武器经验值
     */
    int getExp();

    /**
     * 基础攻击力
     */
    float getAttackPower();

    /**
     * 攻击力加成
     */
    float getAttackPercent();

    /**
     * 基础魔法攻击力
     */
    float getMagicPower();

    /**
     * 魔法攻击力加成
     * mp 表示 magicPower, mana 表示 魔力多少
     */
    float getMagicPercent();

    /**
     * 暴击率加成
     */
    float getCriticalRate();

    void upgrade(int exp, WeaponLevelCfg levelCfg);
}