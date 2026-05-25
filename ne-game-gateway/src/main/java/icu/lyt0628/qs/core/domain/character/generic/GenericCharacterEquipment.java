package icu.lyt0628.qs.core.domain.character.generic;

import icu.lyt0628.qs.core.domain.item.Armor;
import icu.lyt0628.qs.core.domain.item.Weapon;

public interface GenericCharacterEquipment {
    Weapon getWeapon();

    void setWeapon(Weapon weapon);

    // 防具配置
    Armor getHeadArmor();

    void setHeadArmor(Armor armor);

    Armor getBodyArmor();

    void setBodyArmor(Armor armor);

    Armor getLegArmor();

    void setLegArmor(Armor armor);

    Armor getFootArmor();

    void setFootArmor(Armor armor);
}