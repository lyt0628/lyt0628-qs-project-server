package top.kzre.neframework.engine;

import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.rigid.RigidBody;

/**
 * 角色控制器接口，对应 C# 的 ICharacterController。
 * 服务器端用 RigidBody 代替 Transform 表示地面接触。
 */
public interface CharacterController {
    void simulate(float deltaTime);
    void setMoveDirection(Vector3 walkDirection);
    void setVelocityForTimeInterval(Vector3 velocity, float timeInterval);
    void jump();
    void setJumpSpeed(float speed);

    boolean isGrounded();
    float getVerticalSpeed();
    /** 当前所站立的刚体（地面），没有则为 null */
    Transform getGroundTransform();
}