package icu.lyt0628.qs.model.item;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 武器每个等级变化的数据
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeaponLevel {
    /**
     * 防止依赖下标，这里存一份level
     */
    private int level;
    private int exp;
    private float attackPower;
    private float magicPower;
    private float attackPercent;
    private float magicPercent;
    private float criticalRate;

}
