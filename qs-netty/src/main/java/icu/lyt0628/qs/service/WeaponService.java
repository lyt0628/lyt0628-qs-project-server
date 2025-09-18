package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.item.WeaponInstance;
import icu.lyt0628.qs.model.item.WeaponModel;
import reactor.core.publisher.Mono;

public interface WeaponService {
    Mono<WeaponInstance> getWeaponInstance(String weaponId);
    Mono<WeaponModel> getWeaponModel(String classId);
}
