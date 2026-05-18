package icu.lyt0628.qs.core.domain.item;

/**
 * 工厂只能靠边缘接口
 */
public interface WeaponFactory {
    Weapon getWeapon(WeaponFactoryContext context);
}
