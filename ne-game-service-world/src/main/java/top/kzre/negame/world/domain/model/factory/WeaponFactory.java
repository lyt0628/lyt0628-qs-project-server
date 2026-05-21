package top.kzre.negame.world.domain.model.factory;

import top.kzre.negame.world.domain.model.Weapon;
import top.kzre.negame.world.domain.model.WeaponClass;
import top.kzre.negame.world.domain.model.WeaponInstance;

public interface WeaponFactory {
    Weapon getWeapon(WeaponClass weaponClass, WeaponInstance instance);
}
