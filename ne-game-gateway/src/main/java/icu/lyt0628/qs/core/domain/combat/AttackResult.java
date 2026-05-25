package icu.lyt0628.qs.core.domain.combat;

import icu.lyt0628.negame.core.combat.DamageResultStatus;
import icu.lyt0628.negame.core.combat.DamageType;

/**
 * 攻击结算结果（不可变值对象）。
 * 包含一次攻击对单个目标造成的所有信息，可直接用于构造客户端协议。
 */
public record AttackResult(
        String targetId,                // 受击者实体 ID
        int value,                      // 最终伤害/治疗数值
        DamageType type,                // 攻击类型（物理、火焰、治疗等）
        DamageResultStatus status,      // 特殊状态（格挡、闪避等，默认 None）
        boolean isCritical,             // 是否暴击
        String sourceId,                // 攻击来源实体 ID（可为 null）
        boolean killed                  // 本次攻击是否导致目标死亡
) {
    /**
     * 便捷构造器：默认状态为 None，非暴击，未杀伤，无来源
     */
    public AttackResult(String targetId, int value, DamageType type) {
        this(targetId, value, type, DamageResultStatus.None, false, null, false);
    }
}