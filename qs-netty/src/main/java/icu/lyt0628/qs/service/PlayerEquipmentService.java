package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.player.PlayerEquipment;
import reactor.core.publisher.Mono;

public interface PlayerEquipmentService {
    Mono<PlayerEquipment> getPlayerEquipment(String playerId);

    /**
     * 设置武器槽位
     */
    Mono<PlayerEquipment> setRightWeaponSlot(String playerId, int slot, String weaponId);

    /**
     * 设置道具槽位
     */
    Mono<PlayerEquipment> setPropSlot(String playerId, int slot, String propClassId);

    /**
     * 设置魔法槽位
     */
    Mono<PlayerEquipment> setMagicSlot(String playerId, int slot, String magicId);
}
