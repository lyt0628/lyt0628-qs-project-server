package icu.lyt0628.qs.core.domain.item;

/**
 * 道具, 使用道具, 是否是任务道具, 是否是消耗品
 */
public interface Prop extends Item {
    /**
     * 道具是否有效，一般取决与模组是否有效
     */
    boolean isValid();

    /**
     * 在主界面中使用道具，会显示动画和打断.
     */
    void use();

    // TODO 使用冷却 和 是否消耗品属性

    /**
     * 道具是否是消耗品
     */
    boolean isDepletable();

    /**
     * 获取使用冷却时间，单位为秒
     */
    float getCooldown();
}
