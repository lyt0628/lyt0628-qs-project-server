package icu.lyt0628.qs.core.system.player;

import top.kzre.neframework.core.Entity;

/**
 * 玩家随身携带的武器和道具
 * 设置槽位 以及使用对应槽位信息
 *
 */
public interface PlayerEquipmentSystem {
    /**
     * 使用槽位上的道具
     */
    void useProp(Entity client, int index);

    /**
     * 设置道具槽位为某种道具
     */
    void setProp(Entity client, int index, String propClassId);

    /**
     * 装备槽位上的武器, 如果槽位上的武器已经装备就改为卸下武器
     */
    void armLeftWeapon(Entity client, int index);

    /**
     * 设置左手武器槽位为某个武器，需要检查武器是否玩家持有
     * null 表示空置槽位
     */
    void setLeftWeapon(Entity client, int index, String weaponId);

    /**
     * 装备右手武器
     */
    void armRightWeapon(Entity client, int index);
    void setRightWeapon(Entity client, int index, String weaponId);

    /**
     * 装备大型武器，占据两个手位，放在背部的武器,如弓，枪，巨盾
     */
    void armBackWeapon(Entity client);

    void setBackWeapon(Entity client, String weaponId);

}
