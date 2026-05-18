package icu.lyt0628.qs.core.domain.service;

import icu.lyt0628.negame.core.combat.CombatData;
import icu.lyt0628.qs.core.domain.character.generic.GenericCharacterEquipment;

/**
 * 根据防具，武器等加成，计算角色最终的 CombatData
 */
public interface GenericCharacterCombatDataCalculationDomainService {
    /**
     * 计算角色在装备加持下的最终战斗属性
     */
    CombatData compute(CombatData combatData, GenericCharacterEquipment equipment);
}
