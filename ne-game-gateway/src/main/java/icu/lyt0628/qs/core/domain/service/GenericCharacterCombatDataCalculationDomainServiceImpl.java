package icu.lyt0628.qs.core.domain.service;

import icu.lyt0628.negame.core.combat.CombatData;
import icu.lyt0628.qs.core.domain.character.generic.GenericCharacterEquipment;
import icu.lyt0628.qs.core.domain.item.Armor;
import icu.lyt0628.qs.core.domain.item.Weapon;
import org.springframework.stereotype.Service;

@Service
public class GenericCharacterCombatDataCalculationDomainServiceImpl implements GenericCharacterCombatDataCalculationDomainService {

    @Override
    public CombatData compute(CombatData combatData, GenericCharacterEquipment equipment) {
        float totalHealthPercent = 0f;
        float totalDefencePercent = 0f;
        float totalMagicDefencePercent = 0f;

        // 1. 累加所有防具的百分比加成
        Armor head = equipment.getHeadArmor();
        if (head != null) {
            totalHealthPercent += head.getHealthPercent();
            totalDefencePercent += head.getDefencePercent();
            totalMagicDefencePercent += head.getMagicDefencePercent();
        }
        Armor body = equipment.getBodyArmor();
        if (body != null) {
            totalHealthPercent += body.getHealthPercent();
            totalDefencePercent += body.getDefencePercent();
            totalMagicDefencePercent += body.getMagicDefencePercent();
        }
        Armor leg = equipment.getLegArmor();
        if (leg != null) {
            totalHealthPercent += leg.getHealthPercent();
            totalDefencePercent += leg.getDefencePercent();
            totalMagicDefencePercent += leg.getMagicDefencePercent();
        }
        Armor foot = equipment.getFootArmor();
        if (foot != null) {
            totalHealthPercent += foot.getHealthPercent();
            totalDefencePercent += foot.getDefencePercent();
            totalMagicDefencePercent += foot.getMagicDefencePercent();
        }

        // 2. 应用防御和最大生命百分比加成
        float finalDefence = combatData.defense() * (1 + totalDefencePercent);
        float finalMagicDefence = combatData.magicDefense() * (1 + totalMagicDefencePercent);
        float finalMaxHealth = combatData.maxHealth() * (1 + totalHealthPercent);
        // 当前生命值按比例调整（避免卸下装备后超出上限或出现空血）
        float finalHealth = (combatData.health() / combatData.maxHealth()) * finalMaxHealth;
        // 法力值暂不受防具影响，保持不变
        float finalMana = combatData.mana();

        // 3. 武器加成
        float finalAttackPower = combatData.attackPower();
        float finalMagicPower = combatData.magicPower();
        float finalCriticalRate = combatData.criticalRate();
        Weapon weapon = equipment.getWeapon();
        if (weapon != null) {
            // 攻击力 = 基础 + 武器固定值 + 基础 * 武器百分比
            finalAttackPower = combatData.attackPower() + weapon.getAttackPower()
                    + combatData.attackPower() * weapon.getAttackPercent();
            finalMagicPower = combatData.magicPower() + weapon.getMagicPower()
                    + combatData.magicPower() * weapon.getMagicPercent();
            finalCriticalRate = combatData.criticalRate() + weapon.getCriticalRate();
        }

        // 4. 使用 with 方法构造新的 CombatData 实例
        return combatData.withHealth(finalHealth)
                .withMana(finalMana)
                .withAttackPower(finalAttackPower)
                .withMagicPower(finalMagicPower)
                .withDefense(finalDefence)
                .withMagicDefense(finalMagicDefence)
                .withMaxHealth(finalMaxHealth)
                .withMaxMana(combatData.maxMana())   // 无变化，保留原值
                .withCriticalRate(finalCriticalRate);
    }
}