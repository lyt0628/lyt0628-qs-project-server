package icu.lyt0628.qs.core.domain.service;

import icu.lyt0628.qs.core.domain.item.Armor;
import icu.lyt0628.qs.core.domain.item.ArmorLevelCfg;
import icu.lyt0628.qs.core.domain.item.EquipmentMaterial;

import java.util.Map;

/**
 * 流程是，
 * 应用层服务调用ddd服务，ddd服务计算出结果，修改了实时的domain
 * 应用层服务在把domain持久化到数据库中
 * <p>
 * 防具等级，调用防具的升级接口
 */
public interface ArmorUpgradeDomainService {
    /**
     * 这里涉及到两个domain.
     * 防具
     * 材料
     * 所以使用 ddd服务实现. 传进来的参数必须都是 domain。
     */
    void upgrade(Armor armor, Map<EquipmentMaterial, Integer> materials, ArmorLevelCfg armorLevelCfg);
}