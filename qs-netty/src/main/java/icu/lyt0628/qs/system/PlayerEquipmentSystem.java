package icu.lyt0628.qs.system;

import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.core.world.components.GameObject;
import reactor.core.publisher.Mono;

/**
 *
 * TODO 进行 敌人 AI 的设计
 *
 * TODO 故事线推进，美术资源生产
 * 英伦风，恶魔，术士，
 */
public interface PlayerEquipmentSystem {
    Mono<Void> initialize(Entity client, GameObject playerCharacter);
    Mono<Void> equipRightWeapon(Entity client, int slot, String weaponId);
    Mono<Void> unequipRightWeapon(Entity client);
    Mono<Void> equipRightWeapon(GameObject go, int slot, String weaponId);
    Mono<Void> setRightWeaponSlot(Entity client, int slot, String weaponId);
    Mono<Void> useProp(Entity client, int slot);
    Mono<Void> setPropSlot(Entity client, int slot, String propId);
    Mono<Void> castMagic(Entity client, int slot);
    Mono<Void> setMagicSlot(Entity client, int slot, String magicId);
}
