package top.kzre.neframework.engine;

import icu.lyt0628.physics.api.math.Vector3;

/**
 * 角色控制器装饰器基类，实现 ICharacterController 并委托给内部控制器。
 * 子类可以重写需要增强的方法。
 */
public abstract class CharacterControllerDecoratorAdapter implements CharacterController {
    protected final CharacterController inner;

    public CharacterControllerDecoratorAdapter(CharacterController inner) {
        this.inner = inner;
    }

    @Override
    public void simulate(float deltaTime) {
        inner.simulate(deltaTime);
    }

    @Override
    public void setMoveDirection(Vector3 walkDirection) {
        inner.setMoveDirection(walkDirection);
    }

    @Override
    public void setVelocityForTimeInterval(Vector3 velocity, float timeInterval) {
        inner.setVelocityForTimeInterval(velocity, timeInterval);
    }

    @Override
    public void jump() {
        inner.jump();
    }

    @Override
    public void setJumpSpeed(float speed) {
        inner.setJumpSpeed(speed);
    }

    @Override
    public boolean isGrounded() {
        return inner.isGrounded();
    }

    @Override
    public float getVerticalSpeed() {
        return inner.getVerticalSpeed();
    }

    @Override
    public Transform getGroundTransform() {
        return inner.getGroundTransform();
    }
}