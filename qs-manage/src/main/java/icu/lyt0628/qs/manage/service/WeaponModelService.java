package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.item.WeaponModel;
import reactor.core.publisher.Mono;

public interface WeaponModelService {
    Mono<WeaponModel> saveWeaponModel(WeaponModel model);
//    Mono<WeaponModel> getWeaponB
}
