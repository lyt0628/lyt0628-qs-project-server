package icu.lyt0628.qs.core.domain.magic;

import icu.lyt0628.qs.core.Disposable;

/**
 * 魔法
 */
public interface Magic extends Disposable {
    /**
     * 魔法的蓝耗量
     */
    float getManaCost();

    /**
     * 发动魔法
     */
    void cast();

    /**
     * 是否魔法发动的条件
     */
    boolean canCast();

    /**
     * 魔法的冷却时间
     */
    float getCooldownTime();

    /**
     * 获取剩余的冷却时间
     */
    float getCooldownRealtime();

    /**
     * 魔法是否正位于冷却中
     */
    boolean isCooling();

}
