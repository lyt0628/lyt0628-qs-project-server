package icu.lyt0628.qs.core.domain.service;

import icu.lyt0628.negame.core.combat.CombatData;
import icu.lyt0628.qs.core.domain.character.domain.talent.Talent;

/**
 * 从 talent 到 combatData 的计算服务
 */
public interface TalentCombatDataCalculationDomainService {
    CombatData compute(Talent talent, int level);
}
