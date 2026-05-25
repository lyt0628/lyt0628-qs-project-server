package icu.lyt0628.negame.core.combat;

import java.util.Collection;

/**
 * 战斗者所处的上下文, 除了 combater 的核心数据外，
 * 还包括了 像是武器，防具这种对战斗产生影响的抽象
 */
public interface CombaterContext {
    Combater combater();

    /**
     * 该战斗者的战斗数据(经过装备加成后的)
     */
    CombatData getCombatData();

    /**
     * 当前战斗者还生效的战斗效果
     */
    Collection<CombatEffect> combatEffects();
}
