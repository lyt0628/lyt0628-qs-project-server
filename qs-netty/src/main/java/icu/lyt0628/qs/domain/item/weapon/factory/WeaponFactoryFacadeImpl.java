package icu.lyt0628.qs.domain.item.weapon.factory;

import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.item.Weapon;
import icu.lyt0628.qs.repo.WeaponInstanceRepo;
import icu.lyt0628.qs.repo.WeaponModelRepo;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class WeaponFactoryFacadeImpl implements WeaponFactoryFacade {
    private final WeaponModelRepo weaponModelRepo;
    private final WeaponInstanceRepo weaponInstanceRepo;
    private final WeaponFactory weaponFactory;

    public WeaponFactoryFacadeImpl(WeaponModelRepo weaponModelRepo, WeaponInstanceRepo weaponInstanceRepo, WeaponFactoryDispatcher weaponFactory) {
        this.weaponModelRepo = weaponModelRepo;
        this.weaponInstanceRepo = weaponInstanceRepo;
        this.weaponFactory = weaponFactory;
    }

    @Override
    public Mono<Weapon> getWeaponInstance(String weaponId, GameObject go) {
        // 先查找实例数据
        return weaponInstanceRepo.findById(weaponId)
                .flatMap(instance->{
                    String classId = instance.getClassId();
                    return weaponModelRepo.findById(classId)
                            .map(model->{
                                WeaponFactoryContextImpl factoryContext = new WeaponFactoryContextImpl(
                                        weaponId, classId, model, model.getImplementType(), go
                                );
                                return weaponFactory.getWeapon(factoryContext);
                            });
                });
    }

    @Override
    public Mono<Weapon> createWeaponInstance(String weaponId, GameObject go) {
        return null;
    }

    @Override
    public Mono<Void> destroyWeaponInstance(String weaponId) {
        return null;
    }
}
