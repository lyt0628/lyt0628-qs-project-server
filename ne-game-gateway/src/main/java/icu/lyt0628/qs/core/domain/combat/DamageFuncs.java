package icu.lyt0628.qs.core.domain.combat;

import icu.lyt0628.negame.core.combat.Damage;
import icu.lyt0628.negame.core.combat.DamageFunc;

/**
 * 伤害公式工厂（服务端 Lua 环境可直接通过 ne.combat.damageFuncs 调用）
 */
public class DamageFuncs {

    /**
     * 攻击力百分比伤害
     */
    public static DamageFunc attackPowerPercent(float multiplier) {
        return (att, def) -> {
            float raw = att.getCombatData().attackPower() * multiplier;
            return new Damage(raw);
        };
    }

    /**
     * 固定伤害值
     */
    public static DamageFunc fixedDamage(float value) {
        return (att, def) -> new Damage(value);
    }

    /**
     * 攻击力 - 防御力（最低 1）
     */
    public static DamageFunc attackMinusDefense() {
        return (att, def) -> {
            float raw = att.getCombatData().attackPower() - def.getCombatData().defense();
            return new Damage(Math.max(1, raw));
        };
    }

    /**
     * 基于目标最大生命值的百分比伤害
     */
    public static DamageFunc maxHealthPercent(float multiplier) {
        return (att, def) -> {
            float raw = def.getCombatData().maxHealth() * multiplier;
            return new Damage(raw);
        };
    }
}