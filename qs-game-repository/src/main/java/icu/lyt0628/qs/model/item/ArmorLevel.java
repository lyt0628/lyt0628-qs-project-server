package icu.lyt0628.qs.model.item;

import lombok.Data;

@Data
public class ArmorLevel {
    private int level;

    /**
     * 从该等级到下一等级需要的经验值
     */
    private int exp;
    private float healthPercent;
    private float defencePercent;
    private float magicDefencePercent;
}
