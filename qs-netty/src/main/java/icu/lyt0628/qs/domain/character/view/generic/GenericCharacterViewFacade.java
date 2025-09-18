package icu.lyt0628.qs.domain.character.view.generic;

import icu.lyt0628.physics.api.math.Vector2;

/**
 * 视图门面是指约定好了的，有固定支持的控制模模式
 * 实体必须持有约定的组件.
 * 缺乏组件又调用基于它的方式法
 */
public interface GenericCharacterViewFacade {

    /// 基本运动视图

    Vector2 getMoveDirection();
    void setMoveDirection(Vector2 moveDir);
    void setDead(boolean b);
    boolean isDead();

    boolean isGrounded();


    /// 翻滚视图

    /**
     * 是否支持翻滚视图
     */
    boolean dodgeViewP();
    boolean isDodging();
    float getDodgeTime();
    void dodge();
    /**
     * 设置翻滚的速度
     */
    void setDodgeVelocity(Vector2 rollDirection);
    /**
     * 设置翻滚时间
     */
    void setDodgeTime(float dodgeTime);

    /**
     * 设置翻滚的僵直时间
     */
    void setDodgeStopTime(float stopTime);
    /// 简单受击反应视图

    void setHitImpactTime(float impactTime);
    void setHitImpactDirection(Vector2 impactVelocity);
    void setHitImpactSpeed(float speed);
    void setHitStopTime(float stopTime);
    void hit();

    void beginExternalControl();
    void endExternalControl();

    /// 所谓的在这之上的领域，应该就是 system 了
}
