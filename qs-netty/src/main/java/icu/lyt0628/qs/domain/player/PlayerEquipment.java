package icu.lyt0628.qs.domain.player;

import icu.lyt0628.qs.domain.item.Prop;
import icu.lyt0628.qs.domain.item.Weapon;

import java.util.List;

/**
 * 玩家的激活装备
 * 我们不打算完多角色(提供拟态魔法（永续魔法）来提供其他形象)
 * 装备分为左手武器，右手武器和魔法，以及四个活动道具
 * 左右手武器都有三个槽位，大型武器一个槽位
 * 这里持有的运行时实体
 */
public interface PlayerEquipment {

    /**
     * 右手武器的候选实例id
     */
    List<Weapon> getRightWeapons();
    int getRightWeaponSlotCount();
    /// 魔法是角色级别的固有信息，不放到这里来

    /**
     * 获取常驻道具
     */
    List<Prop> getProps();
    void setProp(int slot, Prop prop);
    Prop getProp(int slot);
    void setRightWeapon(int slot, Weapon weapon);
    Weapon getRightWeapon(int slot);
    /**
     * 获取道具槽位数量
     */
    int getPropSlotCount();
}
