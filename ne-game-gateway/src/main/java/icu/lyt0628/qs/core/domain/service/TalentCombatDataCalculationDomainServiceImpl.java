package icu.lyt0628.qs.core.domain.service;

import icu.lyt0628.negame.core.combat.CombatData;
import icu.lyt0628.qs.core.domain.character.domain.talent.Talent;
import org.springframework.stereotype.Service;

@Service
public class TalentCombatDataCalculationDomainServiceImpl implements TalentCombatDataCalculationDomainService {

    /**
     * 影响关系：
     *     力量 -> 攻击力
     *     体力 -> 生命值、防御力
     *     智力 -> 魔法攻击、法力值
     *     敏捷 -> 暴击率、攻击力（附加）
     *     精神 -> 魔法防御
     *     幸运 -> 暴击率（附加）
     * 转换公式：
     *     最大生命 = 体力 * 10 + 等级 * 5
     *     最大法力 = 智力 * 8 + 等级 * 3
     *     攻击力 = 力量 * 2 + 敏捷 * 0.5 + 等级
     *     魔法攻击 = 智力 * 2 + 等级
     *     防御 = 体力 * 1 + 等级 * 0.5
     *     魔法防御 = 精神 * 1 + 等级 * 0.5
     *     暴击率 = 5% + 幸运 * 0.1% + 敏捷 * 0.05%（上限100%）
     */
    @Override
    public CombatData compute(Talent talent, int level) {
        float maxHealth = talent.vitality() * 10 + level * 5;
        float maxMana = talent.intelligence() * 8 + level * 3;
        float attackPower = talent.strength() * 2 + talent.dexterity() * 0.5f + level;
        float magicPower = talent.intelligence() * 2 + level;
        float defence = talent.vitality() + level * 0.5f;
        float magicDefence = talent.spirit() + level * 0.5f;

        // 暴击率：基础5% + 幸运*0.1% + 敏捷*0.05%
        float criticalRate = 0.05f + talent.luck() * 0.001f + talent.dexterity() * 0.0005f;
        if (criticalRate > 1.0f) criticalRate = 1.0f;

        return new CombatData(
                maxHealth,
                maxMana,
                attackPower,
                magicPower,
                defence,
                magicDefence,
                maxHealth,
                maxMana,
                criticalRate
        );
    }
}