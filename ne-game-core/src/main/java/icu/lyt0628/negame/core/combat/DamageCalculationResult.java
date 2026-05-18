package icu.lyt0628.negame.core.combat;

/**
 * 伤害结算细节（领域层纯计算结果，不含任何实体 ID）。
 */
public record DamageCalculationResult(
        int value,                  // 最终伤害值
        DamageType type,            // 伤害类型
        boolean isCritical,         // 是否暴击
        boolean killed              // 是否导致目标死亡
) { }
