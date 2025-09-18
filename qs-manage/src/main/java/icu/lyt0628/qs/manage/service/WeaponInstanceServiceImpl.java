package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.item.WeaponInstance;
import icu.lyt0628.qs.repo.WeaponInstanceRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class WeaponInstanceServiceImpl implements WeaponInstanceService{
    private final WeaponInstanceRepo weaponInstanceRepo;

    public WeaponInstanceServiceImpl(WeaponInstanceRepo weaponInstanceRepo) {
        this.weaponInstanceRepo = weaponInstanceRepo;
    }

    @Override
    public Mono<WeaponInstance> saveWeaponInstance(WeaponInstance weaponInstance) {
        return weaponInstanceRepo.save(weaponInstance);
    }

    @Override
    public Mono<WeaponInstance> getWeaponInstanceById(String id) {
        return weaponInstanceRepo.findById(id);
    }

}
