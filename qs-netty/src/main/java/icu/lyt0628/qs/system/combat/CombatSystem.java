package icu.lyt0628.qs.system.combat;

import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.core.world.components.GameObject;

/**
 * ECS 执行通用战斗计算
 */
public interface CombatSystem {
    /**
     * 修改战斗者的血量
     */
    void setHp(GameObject gameObject, float newHp);
    void changeHp(GameObject gameObject, float hpDelta);

    /**
     *  我们把攻击参数分为三个部分，
     *  1. 来自 攻击者角色的数据，由 Combater，CombatEffect 等数据组件维护
     *  2. 来自攻击上下文的数据，像是武器加成，技能加成等，由调用上下文提供
     *  3. 来自 攻击接受者的数据
     *
     *  一次攻击需要提供下面三个数据
     *  1. 攻击者id
     *  2. 被攻击者id
     *  3. 攻击上下文
     *
     *  现在考虑简单的情况，给被攻击造成10点固定伤害，调用 CombatAwake 生命周期
     *
     */
    void attack(Entity client, String entityId, String[] targetIds, AttackContext context);

}
