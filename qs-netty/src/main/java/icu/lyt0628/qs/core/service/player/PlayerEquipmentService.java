package icu.lyt0628.qs.core.service.player;

import icu.lyt0628.qs.engine.GameObject;
import icu.lyt0628.qs.model.player.PlayerEquipment;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

/**
 * UI界面中 角色装备部分的直接处理程序
 */
public interface PlayerEquipmentService {
    Mono<PlayerEquipment> getPlayerEquipment(String playerId);



    Mono<Void> equipWeapon(Entity client, int slot, String weaponId);
    Mono<Void> switchWeapon(Entity client);
    /**
     * 玩家卸装武器
     */
    Mono<Void> unequipWeapon(Entity client);

    /**
     * 设置武器槽位
     */
    Mono<Void> setWeaponSlot(Entity client, int slot, String weaponId);

    /**
     * 使用槽位上的物品
     */
    Mono<Void> useProp(Entity client, int slot);

    /**
     * 设置物品槽位
     */
    Mono<Void> setPropSlot(Entity client, int slot, String propId);

}
