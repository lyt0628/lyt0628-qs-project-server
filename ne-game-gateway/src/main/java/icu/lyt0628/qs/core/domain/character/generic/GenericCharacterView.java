package icu.lyt0628.qs.core.domain.character.generic;

import icu.lyt0628.physics.api.math.Vector2Interface;
import icu.lyt0628.qs.core.domain.character.support.CharacterDodgeView;
import icu.lyt0628.qs.core.domain.character.support.CharacterHitView;
import icu.lyt0628.qs.core.domain.character.support.CharacterLocomotionView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateMachine;

@Slf4j
public final class GenericCharacterView {
    private final StateMachine<String, String> stateMachine;
    private final CharacterLocomotionView locomotionView;
    private final CharacterDodgeView dodgeView;
    private final CharacterHitView hitView;
    private final DefaultGenericCharacterModelListener modelListener = new DefaultGenericCharacterModelListener();

    private GenericCharacterModel model;

    public GenericCharacterView(StateMachine<String, String> stateMachine, CharacterLocomotionView locomotionView, CharacterDodgeView dodgeView, CharacterHitView hitView, GenericCharacterModel model) {
        this.stateMachine = stateMachine;
        this.locomotionView = locomotionView;
        this.dodgeView = dodgeView;
        this.hitView = hitView;
        setModel(this.model);
    }

    public GenericCharacterView(StateMachine<String, String> stateMachine, CharacterLocomotionView locomotionView, CharacterDodgeView dodgeView, CharacterHitView hitView) {
        if(stateMachine == null){
            throw new IllegalArgumentException("Argument stateMachine cannot be null.");
        }
        if(locomotionView == null){
            throw new IllegalArgumentException("Argument locomotionView cannot be null.");
        }
        if(dodgeView == null){
            throw new IllegalArgumentException("Argument dodgeView cannot be null.");
        }
        if(hitView == null){
            throw new IllegalArgumentException("Argument hitView cannot be null.");
        }
        this.stateMachine = stateMachine;
        this.locomotionView = locomotionView;
        this.dodgeView = dodgeView;
        this.hitView = hitView;
    }

    public void setModel(GenericCharacterModel model) {
        if(this.model != null){
            this.model.removeListener(modelListener);
        }
        this.model = model;
        if(this.model != null){
            model.addListener(modelListener);
        }
        // 设置基础表现，武器的装配是复杂的，但是防具的装备是瞬时的，固定位置的，所以武器的装配使用mvc模式ok


    }

    
    public Vector2Interface getMoveDirection() {
        return locomotionView.getMoveVelocity();
    }

    
    public void setMoveDirection(Vector2Interface moveDir) {
        locomotionView.setMoveVelocity(moveDir);
    }

    private void handleCharacterDie() {
        if(locomotionView.isDead()){
            return;
        }
        locomotionView.die();
    }

    
    public boolean isDead() {
        if(locomotionView != null){
            return  locomotionView.isDead();
        }

        return false;
    }

    public boolean dodgeViewP() {
        return dodgeView != null;
    }

    
    public boolean isDodging() {
        // 没有组件自然不可能进行翻滚
        if(dodgeView == null) return false;
        return dodgeView.isDodging();
    }

    
    public float getDodgeTime() {
        // 状态 getter 可以用有意义的默认值
        if (dodgeView != null) {
            return dodgeView.getElapsedTime();
        }
        return 0f;
    }


    
    public void dodge() {
        if(dodgeView != null){
            // 对状态机发送信息的方法 放在 view 中.
            dodgeView.dodge();
        }
    }

    
    public void setDodgeVelocity(Vector2Interface dodgeDirection) {
        if(dodgeView != null){
            dodgeView.velocity = dodgeDirection;
        }
    }


    
    public void setDodgeTime(float dodgeTime) {
        if (dodgeView != null){
            dodgeView.dodgeTime = dodgeTime;
        }
    }

    
    public void setDodgeStopTime(float stopTime) {
        if(dodgeView != null){
            dodgeView.stopTime = stopTime;
        }
    }

    
    public void setHitImpactTime(float impactTime) {
        if(hitView != null){
            hitView.impactTime = impactTime;
        }
    }


    
    public void setHitImpactDirection(Vector2Interface direction) {
        if(hitView != null){
            hitView.impactDirection = direction;
        }
    }

    
    public void setHitImpactSpeed(float speed) {
        if(hitView != null){
            hitView.impactSpeed = speed;
        }
    }

    
    public void setHitStopTime(float stopTime) {
        if(hitView != null){
            hitView.stopTime = stopTime;
        }
    }

    
    public void hit() {
        if(hitView != null){
            hitView.hit();
        }
        // TODO 否则丢日志
    }

    
    public void beginExternalControl() {

    }

    
    public void endExternalControl() {

    }

    private class DefaultGenericCharacterModelListener implements GenericCharacterModelListener {

        
        public void onEvent(GenericCharacterModelEvent e, GenericCharacterModel model) {
            if(e == GenericCharacterModelEvent.CHARACTER_DIE){
                GenericCharacterView.this.handleCharacterDie();
            }
        }
    }

}
