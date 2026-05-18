package icu.lyt0628.qs.core.domain.service;

import icu.lyt0628.qs.core.domain.item.EquipmentMaterial;
import icu.lyt0628.qs.core.domain.item.Weapon;
import icu.lyt0628.qs.core.domain.item.WeaponLevelCfg;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class WeaponUpgradeDomainServiceImpl implements WeaponUpgradeDomainService {
    @Override
    public void upgrade(Weapon weapon, Map<EquipmentMaterial, Integer> materials, WeaponLevelCfg weaponLevelCfg) {
        int totalExp = 0;
        for (Map.Entry<EquipmentMaterial, Integer> entry : materials.entrySet()) {
            var m = entry.getKey();
            var count = entry.getValue();
            totalExp += m.exp() * count;
        }
        weapon.upgrade(totalExp, weaponLevelCfg);
    }
}
