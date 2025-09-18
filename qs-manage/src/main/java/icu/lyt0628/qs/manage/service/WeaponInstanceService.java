package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.item.WeaponInstance;
import reactor.core.publisher.Mono;

public interface WeaponInstanceService {
    Mono<WeaponInstance> saveWeaponInstance(WeaponInstance weaponInstance);
    Mono<WeaponInstance> getWeaponInstanceById(String id);
}
