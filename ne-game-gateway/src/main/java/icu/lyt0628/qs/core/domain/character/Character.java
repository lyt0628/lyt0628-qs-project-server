package icu.lyt0628.qs.core.domain.character;

import icu.lyt0628.physics.api.math.Vector2Interface;
import icu.lyt0628.qs.core.domain.Living;

public interface Character extends Living {
    /**
     * 执行简单受击表现。是触发型表现，无法引用 mvc 模式。
     *
     * @param direction  伤害的冲击方向
     * @param speed      击退速度
     * @param impactTime 伤害的冲击时间
     * @param stopTime   冲击后的僵直速度
     */
    void hit(Vector2Interface direction, float speed, float impactTime, float stopTime);

    /**
     * @param direction 执行角色移动方向和速度
     */
    void setMoveDirection(Vector2Interface direction);

    void beginExternalControl();

    void endExternalControl();


}
