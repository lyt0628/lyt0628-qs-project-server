package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.player.PlayerInventory;
import reactor.core.publisher.Mono;

public interface PlayerInventoryService {
    Mono<PlayerInventory> getPlayerInventory(String playerId);
    Mono<PlayerInventory> addWeapon(String playerId, String weaponId);
    Mono<PlayerInventory> addProp(String playerId, String propId, int count);
}
