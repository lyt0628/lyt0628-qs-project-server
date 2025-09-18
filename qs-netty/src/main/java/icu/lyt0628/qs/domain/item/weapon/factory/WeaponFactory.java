package icu.lyt0628.qs.domain.item.weapon.factory;

import icu.lyt0628.qs.domain.item.Weapon;

/**
 * 工厂只能靠边缘接口
 */
public interface WeaponFactory {
    Weapon getWeapon(WeaponFactoryContext context);
}
