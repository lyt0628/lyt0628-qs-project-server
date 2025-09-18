package icu.lyt0628.qs.system;

import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.domain.item.UseWeaponSkillStage;
import reactor.core.publisher.Mono;

public interface WeaponActionSystem {
    Mono<Void> useWeaponLightAttack(Entity client, String entityId, String[] targetIds, UseWeaponSkillStage stage);
}
