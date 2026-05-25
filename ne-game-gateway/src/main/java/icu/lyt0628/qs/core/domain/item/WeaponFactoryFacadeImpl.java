package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.repo.WeaponModelRepo;
import icu.lyt0628.qs.repo.WeaponRepo;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import top.kzre.neframework.engine.GameObject;

@Component
public class WeaponFactoryFacadeImpl implements WeaponFactoryFacade {
    private final WeaponModelRepo weaponModelRepo;
    private final WeaponRepo weaponRepo;
    private final WeaponFactory weaponFactory;

    public WeaponFactoryFacadeImpl(WeaponModelRepo weaponModelRepo, WeaponRepo weaponRepo, WeaponFactoryDispatcher weaponFactory) {
        this.weaponModelRepo = weaponModelRepo;
        this.weaponRepo = weaponRepo;
        this.weaponFactory = weaponFactory;
    }

    @Override
    public Mono<Weapon> getWeaponInstance(String weaponId, GameObject go) {
        // 先查找实例数据
        return weaponRepo.findById(weaponId)
                .flatMap(instance -> {
                    String classId = instance.getClassId();
                    int level = instance.getLevel();
                    int exp = instance.getExp();
                    return weaponModelRepo.findById(classId)
                            .map(model -> {
                                WeaponFactoryContextImpl factoryContext = new WeaponFactoryContextImpl(
                                        weaponId, level, exp, classId, model, model.getImplementType(), go, model.getModule()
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
