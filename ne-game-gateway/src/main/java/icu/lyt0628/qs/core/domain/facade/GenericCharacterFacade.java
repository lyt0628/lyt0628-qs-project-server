package icu.lyt0628.qs.core.domain.facade;

import icu.lyt0628.qs.core.domain.item.Armor;
import icu.lyt0628.qs.core.domain.item.Weapon;
import top.kzre.neframework.core.Entity;

/**
 * 封装 ECS，不让 应用服务层接触到 ecs 世界
 */
public interface GenericCharacterFacade {
    /**
     * 判断实体 是否是 GenericCharacter 并且携带指定武器
     */
    boolean isEquipWeapon(Entity client, String entityId, String weaponId);

    Armor getArmor(Entity client, String entityId, String armorId);

    Weapon getWeapon(Entity client, String entityId, String armorId);
}
