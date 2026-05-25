package top.kzre.negame.world.domain.model.factory;

import org.springframework.stereotype.Component;
import top.kzre.negame.world.domain.model.Weapon;
import top.kzre.negame.world.domain.model.WeaponClass;
import top.kzre.negame.world.domain.model.WeaponInstance;

@Component
public class WeaponFactoryImpl implements WeaponFactory {
    @Override
    public Weapon getWeapon(WeaponClass weaponClass, WeaponInstance instance) {
        return null;
    }
}
