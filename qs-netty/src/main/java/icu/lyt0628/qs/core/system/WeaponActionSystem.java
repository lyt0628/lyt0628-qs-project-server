package icu.lyt0628.qs.core.system;

import icu.lyt0628.qs.core.domain.item.UseWeaponSkillStage;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

public interface WeaponActionSystem {
    Mono<Void> useWeaponLightAttack(Entity client, String entityId, String[] targetIds, UseWeaponSkillStage stage);
}
