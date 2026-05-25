package icu.lyt0628.qs.core.system;

import icu.lyt0628.qs.core.domain.item.UseWeaponSkillStage;
import icu.lyt0628.qs.core.system.generic_character.GenericCharacterActionResult;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.engine.GameObject;

/**
 * GenericCharacter
 */
@Deprecated
public interface GenericCharacterSystem {
    // TODO 提供api 给已知上下文的对象使用
    Mono<GenericCharacterActionResult> useWeaponLightAttack(Entity client, String entityId, String[] targets, UseWeaponSkillStage stage);

    /**
     * 卸下武器可以直接进行但是装备武器就必须在， 持有武器实体的上下文中执行了
     * 比如果 playerEquipment
     */
    Mono<Void> unequipWeapon(Entity client, String entityId);

    Mono<Void> unequipWeapon(GameObject go);
}
