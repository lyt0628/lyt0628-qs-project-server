package top.kzre.negame.world.domain.model;

/**
 * 武器类行为策略，用于将脚本分离出来
 */
public interface WeaponClassModule {
    void lightAttack();
    void heavyAttack();
    void onEquip();
    void onUnequip();
}
