package icu.lyt0628.qs.domain.combat;

/**
 * Combater 就是完全的遵守 ECS 模式，
 * 虽然说，计算逻辑全部放到系统
 * 但是基本的领域还是必须体现在接口上
 * 战斗者的数据由系统维护
 * 核心 Combater 数据接口
 * 作为核心运行时数据实体 Combater 使用值类型
 */
public interface Combater {
    Combater withHealth(float health);
    Combater withMana(float mana);
    Combater withAttackPower(float attackPower);
    Combater withMagicPower(float magicPower);
    Combater withDefence(float defence);
    Combater withMagicDefence(float magicDefence);
    Combater withMaxHealth(float maxHealth);
    Combater withMaxMana(float maxMana);
    float health();
    float mana();
    float attackPower();
    float magicPower();
    float defence();
    float magicDefence();
    float maxHealth();
    float maxMana();
}


