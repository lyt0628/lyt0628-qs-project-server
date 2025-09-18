package icu.lyt0628.qs.domain.character.view.generic;

import icu.lyt0628.physics.api.math.Vector2;
import icu.lyt0628.qs.core.world.components.KinematicCharacterController;
import icu.lyt0628.qs.core.world.components.ObjectBehaviourBase;
import icu.lyt0628.qs.domain.character.view.support.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Scope;
import org.springframework.statemachine.StateMachine;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Scope("prototype")
public class GenericCharacterViewFacadeBehaviour extends ObjectBehaviourBase
   implements GenericCharacterViewFacade {
    private KinematicCharacterController characterController;
    private StateMachine<String, String> stateMachine;
    private CharacterLocomotionView locomotionView;
    private CharacterCrouchView crouchView;
    private CharacterDodgeView dodgeView;
    private CharacterHitView hitView;

    // 服务器到客户端可以直接用终端领域对象同步
    // 但是客户端到服务端行动必须从初始行动开始，要确保逻辑在服务器进行
    @Override
    public void start() {
        var go = getGameObject();
        characterController = go.getComponent(KinematicCharacterController.class);
        locomotionView = go.getComponent(CharacterLocomotionView.class);
        if(go.containsComponent(CharacterHitView.class)){
            hitView = go.getComponent(CharacterHitView.class);
        }

        CharacterStateMachineHolder stateMachineHolder = go.getComponent(CharacterStateMachineHolder.class);
        stateMachine = stateMachineHolder.getStateMachine();

        // 分散功能的控制应当是可选的，其实还是看确定啦
        if(go.containsComponent(CharacterDodgeView.class)){
            dodgeView = go.getComponent(CharacterDodgeView.class);
        }
    }

    @Override
    public Vector2 getMoveDirection() {
        return locomotionView.getMoveVelocity();
    }

    @Override
    public void setMoveDirection(Vector2 moveDir) {
        locomotionView.setMoveVelocity(moveDir);
    }

    @Override
    public void setDead(boolean b) {
        // 发送死亡消息, 状态常量在谁手上,就由谁来处理消息
        if(locomotionView != null){
            if(b == isDead()){
                return;
            }

            locomotionView.die();
        }
    }

    @Override
    public boolean isDead() {
        if(locomotionView != null){
            return  locomotionView.isDead();
        }

        return false;
    }



    @Override
    public boolean isGrounded() {
        return characterController.isGrounded();
    }

    @Override
    public boolean dodgeViewP() {
        return dodgeView != null;
    }

    @Override
    public boolean isDodging() {
        // 没有组件自然不可能进行翻滚
        if(dodgeView == null) return false;
        return dodgeView.isDodging();
    }

    @Override
    public float getDodgeTime() {
        // 状态 getter 可以用有意义的默认值
        if (dodgeView != null) {
            return dodgeView.getElapsedTime();
        }
        return 0f;
    }


    @Override
    public void dodge() {
        if(dodgeView != null){
            // 对状态机发送信息的方法 放在 view 中.
            dodgeView.dodge();
        }
    }

    @Override
    public void setDodgeVelocity(Vector2 dodgeDirection) {
        if(dodgeView != null){
            dodgeView.velocity = dodgeDirection;
        }
    }


    @Override
    public void setDodgeTime(float dodgeTime) {
        if (dodgeView != null){
            dodgeView.dodgeTime = dodgeTime;
        }
    }

    @Override
    public void setDodgeStopTime(float stopTime) {
        if(dodgeView != null){
            dodgeView.stopTime = stopTime;
        }
    }

    @Override
    public void setHitImpactTime(float impactTime) {
        if(hitView != null){
            hitView.impactTime = impactTime;
        }
    }


    @Override
    public void setHitImpactDirection(Vector2 direction) {
        if(hitView != null){
            hitView.impactDirection = direction;
        }
    }

    @Override
    public void setHitImpactSpeed(float speed) {
        if(hitView != null){
            hitView.impactSpeed = speed;
        }
    }

    @Override
    public void setHitStopTime(float stopTime) {
        if(hitView != null){
            hitView.stopTime = stopTime;
        }
    }

    @Override
    public void hit() {
        if(hitView != null){
            hitView.hit();
        }
        // TODO 否则丢日志
    }

    @Override
    public void beginExternalControl() {

    }

    @Override
    public void endExternalControl() {

    }


}
