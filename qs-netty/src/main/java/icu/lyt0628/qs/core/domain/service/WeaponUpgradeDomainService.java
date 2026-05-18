package icu.lyt0628.qs.core.domain.service;

import icu.lyt0628.qs.core.domain.item.EquipmentMaterial;
import icu.lyt0628.qs.core.domain.item.Weapon;
import icu.lyt0628.qs.core.domain.item.WeaponLevelCfg;

import java.util.Map;

/**
 * 注意区分应用层服务（web三层架构） 和 ddd服务
 * 武器升级服务
 */
public interface WeaponUpgradeDomainService {
    /**
     * 这里涉及到两个domain.
     * 防具
     * 材料
     * 所以使用 ddd服务实现. 传进来的参数必须都是 domain。
     */
    void upgrade(Weapon weapon, Map<EquipmentMaterial, Integer> materials, WeaponLevelCfg weaponLevelCfg);
}
