package icu.lyt0628.qs.domain.item.weapon.factory;

import icu.lyt0628.qs.model.item.WeaponImplementType;

public interface WeaponFactoryRegistry {
    /**
     * @param weaponClassId 物品的类别id
     * @param factory 工厂
     */
    void registerByClassId(String weaponClassId, WeaponFactory factory);
    void registerByImplementType(WeaponImplementType implementType, WeaponFactory factory);
}
