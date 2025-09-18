package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.item.WeaponInstance;
import icu.lyt0628.qs.model.item.WeaponModel;
import icu.lyt0628.qs.repo.WeaponInstanceRepo;
import icu.lyt0628.qs.repo.WeaponModelRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class WeaponServiceImpl implements WeaponService{
    private final WeaponInstanceRepo weaponInstanceRepo;
    private final WeaponModelRepo weaponModelRepo;

    public WeaponServiceImpl(WeaponInstanceRepo weaponInstanceRepo, WeaponModelRepo weaponModelRepo) {
        this.weaponInstanceRepo = weaponInstanceRepo;
        this.weaponModelRepo = weaponModelRepo;
    }

    @Override
    public Mono<WeaponInstance> getWeaponInstance(String weaponId) {
        return weaponInstanceRepo.findById(weaponId);
    }

    @Override
    public Mono<WeaponModel> getWeaponModel(String classId) {
        return weaponModelRepo.findById(classId);
    }
}
