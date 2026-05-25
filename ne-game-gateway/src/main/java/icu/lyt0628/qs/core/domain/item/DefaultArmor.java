package icu.lyt0628.qs.core.domain.item;


import icu.lyt0628.qs.model.item.ArmorSlot;
import icu.lyt0628.qs.model.item.ArmorType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Map;

/**
 * 防具的主要功能是对传导进来的伤害形式进行削减，
 * 我们以简单基数值+比例削减
 * 当伤害低于基数值的时候不会造成伤害，
 * 大于基数值时候，减去基数值的部分乘以比例造成伤害.
 * 防具只需要向外提供信息就好,防具本身没有行为的
 */
@Data
@ToString
@AllArgsConstructor
public class DefaultArmor implements Armor {
    private final String id;
    private final String classId;
    private final ArmorType armorType;
    private final ArmorSlot slot;
    private int level;
    private int exp;
    private float healthPercent;
    private float defencePercent;
    private float magicDefencePercent;

    @Override
    public void upgrade(int exp, ArmorLevelCfg cfg) {
        int totalExp = this.exp + (int) exp;          // 累加经验（假设经验值为整数）
        int currentLevel = this.level;
        int remainingExp = totalExp;
        int newLevel = currentLevel;
        Map<Integer, ArmorLevel> levelMap = cfg.levelMap();
        ArmorLevel levelCfg = levelMap.get(newLevel);

        // 如果当前等级已无配置（即已达最高级），无法升级
        if (levelCfg == null) {
            return;
        }

        // 循环升级：经验足够则提升等级，直到无法再升
        while (remainingExp >= levelCfg.exp()) {
            remainingExp -= levelCfg.exp();
            newLevel++;
            levelCfg = levelMap.get(newLevel);
            if (levelCfg == null) {
                // 达到最高级，剩余经验丢弃
                remainingExp = 0;
                break;
            }
        }

        // 更新防具状态
        this.level = newLevel;
        this.exp = remainingExp;

        // 更新新等级的百分比属性（若达到最高级，levelCfg 可能为 null，此时取最高级配置）
        if (levelCfg == null) {
            levelCfg = levelMap.get(this.level); // 获取最高级配置
        }
        if (levelCfg != null) {
            this.healthPercent = levelCfg.healthPercent();
            this.defencePercent = levelCfg.defencePercent();
            this.magicDefencePercent = levelCfg.magicDefencePercent();
        }
    }

}
