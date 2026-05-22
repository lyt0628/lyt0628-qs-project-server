package top.kzre.negame.world.domain.model.builder;

import org.springframework.stereotype.Component;
import top.kzre.negame.world.domain.model.Weapon;
import top.kzre.negame.world.domain.model.factory.WeaponFactory;
import top.kzre.negame.world.domain.model.repo.WeaponClassRepo;
import top.kzre.negame.world.domain.model.repo.WeaponInstanceRepo;

//@Component
public class WeaponBuilderImpl implements WeaponBuilder {
    private final WeaponFactory factory;
    private final WeaponInstanceRepo instanceRepo;
    private final WeaponClassRepo classRepo;
    public WeaponBuilderImpl(WeaponFactory factory, WeaponInstanceRepo instanceRepo, WeaponClassRepo classRepo) {
        this.factory = factory;
        this.instanceRepo = instanceRepo;
        this.classRepo = classRepo;
    }

    @Override
    public Weapon craeteWeapon(String weaponId) {
        return null;
    }
}
