package icu.lyt0628.qs.core.service;

import icu.lyt0628.qs.core.model.WeaponInstance;
import icu.lyt0628.qs.model.item.WeaponModel;
import icu.lyt0628.qs.repo.WeaponModelRepo;
import icu.lyt0628.qs.repo.WeaponRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class WeaponServiceImpl implements WeaponService {
    private final WeaponRepo weaponRepo;
    private final WeaponModelRepo weaponModelRepo;

    public WeaponServiceImpl(WeaponRepo weaponRepo, WeaponModelRepo weaponModelRepo) {
        this.weaponRepo = weaponRepo;
        this.weaponModelRepo = weaponModelRepo;
    }

    @Override
    public Mono<WeaponInstance> getWeaponInstance(String weaponId) {
        return weaponRepo.findById(weaponId)
                .flatMap(weapon -> weaponModelRepo.findById(weapon.getClassId())
                        .map(model -> WeaponInstance.of(weapon, model))
                );
    }

    @Override
    public Mono<WeaponModel> getWeaponModel(String classId) {
        return weaponModelRepo.findById(classId);
    }
}
