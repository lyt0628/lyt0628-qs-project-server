package icu.lyt0628.qs.domain.item.weapon.factory;

import icu.lyt0628.qs.domain.item.Weapon;
import icu.lyt0628.qs.model.item.WeaponImplementType;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class WeaponFactoryDispatcher
    implements WeaponFactory, WeaponFactoryRegistry {
    private final ConcurrentHashMap<String, WeaponFactory> classFactoryMap = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<WeaponImplementType, WeaponFactory> implementFactoryMap = new ConcurrentHashMap<>();
    public WeaponFactoryDispatcher(SimpleModuleWeaponFactory simpleModuleWeaponFactory){
        registerByImplementType(WeaponImplementType.SIMPLE_MODULE_WEAPON, simpleModuleWeaponFactory);
    }

    @Override
    public Weapon getWeapon(WeaponFactoryContext context) {
        WeaponFactory factory = null;
        // 有 根据 classId 注册就用classId
        factory = resolveWeaponFactory(context);

        assert factory != null;
        return factory.getWeapon(context);
    }

    private WeaponFactory resolveWeaponFactory(WeaponFactoryContext context) {
        WeaponFactory factory;
        if(classFactoryMap.containsKey(context.getClassId())){
            factory = classFactoryMap.get(context.getClassId());
        }else if(implementFactoryMap.containsKey(context.getImplementType())){
            factory = implementFactoryMap.get(context.getImplementType());
        }else {
            throw new RuntimeException();
        }
        return factory;
    }

    @Override
    public void registerByClassId(String weaponClassId, WeaponFactory factory) {
        classFactoryMap.put(weaponClassId, factory);
    }

    @Override
    public void registerByImplementType(WeaponImplementType implementType, WeaponFactory factory) {
        implementFactoryMap.put(implementType, factory);
    }
}
