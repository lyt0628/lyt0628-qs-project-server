package icu.lyt0628.qs.core.domain.service;

import icu.lyt0628.qs.core.domain.item.Armor;
import icu.lyt0628.qs.core.domain.item.ArmorLevelCfg;
import icu.lyt0628.qs.core.domain.item.EquipmentMaterial;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ArmorUpgradeDomainServiceImpl implements ArmorUpgradeDomainService {

    @Override
    public void upgrade(Armor armor, Map<EquipmentMaterial, Integer> materials, ArmorLevelCfg armorLevelCfg) {
        int totalExp = 0;
        for (Map.Entry<EquipmentMaterial, Integer> entry : materials.entrySet()) {
            var m = entry.getKey();
            var count = entry.getValue();
            totalExp += m.exp() * count;
        }

        armor.upgrade(totalExp, armorLevelCfg);
    }
}
