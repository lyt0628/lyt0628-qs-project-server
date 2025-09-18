package icu.lyt0628.qs.domain.item;

import icu.lyt0628.qs.domain.item.weapon.WeaponSkillContext;
import icu.lyt0628.qs.model.item.WeaponType;

/**
 * 现阶段，我们伤害检测的策略是由客户端主导，向上汇报受到攻击的对象
 * 不过在服务器，是由 ECS 的 S 完成的交互，因此只要完全的暴露出数值就好
 * 考虑到后续拓展，这里还是将 Model 和 Domain 分开表示
 *
 * 来考虑武器设计成什么样子,
 */
public interface Weapon extends Item {
    /**
     * 我们要明确区分武器类型吗，还是需要的不过要比较细节
     *
     */
    WeaponType getWeaponType();

    /**
     * 使用武器的轻攻击技能.
     */
    void lightAttack(WeaponSkillContext context);
    void unequip();
    void equip();
}