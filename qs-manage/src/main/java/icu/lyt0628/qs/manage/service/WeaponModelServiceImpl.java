package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.item.WeaponModel;
import icu.lyt0628.qs.repo.WeaponModelRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class WeaponModelServiceImpl implements WeaponModelService{
    private final WeaponModelRepo weaponModelRepo;

    public WeaponModelServiceImpl(WeaponModelRepo weaponModelRepo) {
        this.weaponModelRepo = weaponModelRepo;
    }

    @Override
    public Mono<WeaponModel> saveWeaponModel(WeaponModel model) {
        return weaponModelRepo.save(model);
    }
}
