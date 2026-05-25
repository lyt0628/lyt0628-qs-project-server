package top.kzre.negame.game.player.component;

import icu.lyt0628.qs.core.domain.item.Prop;
import icu.lyt0628.qs.core.domain.item.Weapon;

import java.util.List;

/**
 * 玩家的激活装备
 */
public interface PlayerEquipment {

    List<Weapon> getWeapons();

    List<Prop> getProps();

    void setPropSlot(int slot, Prop prop);

    Prop getProp(int slot);

    void setWeaponSlot(int slot, Weapon weapon);

    Weapon getWeapon(int slot);

    void switchWeapon();

    Weapon getCurrentWeapon();
}