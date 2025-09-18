package icu.lyt0628.qs.domain.item;

import lombok.Data;

/**
 * 防具的主要功能是对传导进来的伤害形式进行削减，
 * 我们以简单基数值+比例削减
 * 当伤害低于基数值的时候不会造成伤害，
 * 大于基数值时候，减去基数值的部分乘以比例造成伤害.
 * 防具只需要向外提供信息就好,防具本身没有行为的
 */
@Data
public class DefaultArm {
    /**
     * 低阈值，高减免比例
     */
    private float impactThreshold;
    private float impactRatio;
    /**
     * 切割伤害有高阈值，但是减免比例
     */
    private float cutThreshold;
    private float curRatio;
    /**
     * 视装备，差距大
     */
    private float thunderThreshold;
    private float thunderRatio;
    /**
     * 视装备，差距大
     */
    private float burnThreshold;
    private float burnRatio;

}
