package icu.lyt0628.qs.core.domain.character.support;

import icu.lyt0628.physics.api.math.Vector2Interface;


/**
 * 行为上下文, 影响行为进行的动态数据
 */
public interface BehaviourContext {
    /**
     * 一般行为的指示方向, 如果是像投掷一样的技能
     * 需要 3D 方向,但这个输入不是通用控制, 需要独立消息
     * 因此不会放到这个接口中
     * 所有行为视图共享一个上下文
     */
    Vector2Interface getDirection();

}
