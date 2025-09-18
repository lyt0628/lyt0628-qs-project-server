package icu.lyt0628.qs.domain.character.view.support;

import icu.lyt0628.physics.api.math.QuaternionImpl;
import icu.lyt0628.physics.api.math.Vector2;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.math.Vector3Impl;
import icu.lyt0628.physics.api.util.Vector3Utils;
import icu.lyt0628.qs.core.world.GameWorld;
import icu.lyt0628.qs.core.world.components.KinematicCharacterController;
import icu.lyt0628.qs.core.world.components.ObjectBehaviourBase;
import icu.lyt0628.qs.core.world.components.Transform;
import icu.lyt0628.qs.domain.character.domain.generic.config.factory.CharacterCreationContext;
import icu.lyt0628.qs.domain.character.domain.generic.config.factory.CharacterInitializationContext;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Scope;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineBuilder;
import org.springframework.statemachine.listener.StateMachineListener;
import org.springframework.statemachine.state.State;
import org.springframework.statemachine.transition.Transition;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Objects;

/**
 * 角色翻滚控制.
 * 一般的使用方法就是， 先set 数据，然后进入状态
 * 这个翻滚是简单的四向翻滚，只会向前后左右和偏前方四个方向
 * 对于靠近前方的任意方向，会强制转成目标方向然后进行翻滚
 * 对与向后的方向，就简化为 左，右，后，三个极限方向
 * TODO 约定好翻滚的无敌时间
 */
@Slf4j
@Component
@Scope("prototype")
public class CharacterDodgeView extends ObjectBehaviourBase
        implements BehaviourView, StateMachineListener<String, String> {
    public static final String STATE_DODGE = "STATE_DODGE";
    public static final String EVENT_DODGE = "EVENT_DODGE";
    public static final String EVENT_DODGE_END = "EVENT_DODGE_END";


    private StateMachine<String, String> stateMachine;
    private KinematicCharacterController characterController;


    /**
     * 方向误差，如果与 四向 差距小于这个角度的话，就直接简化为四向
     */
    private static final float DIRECTION_ERROR = 15;

    /**
     * 翻滚的速度，矢量, 相对于世界座标系
     */
    public Vector2 velocity;

    public float dodgeTime = 1;
    public float stopTime = 0.5f;

    /**
     * 翻滚开始到现在进行的时间，用于进行无敌状态时间判定
     * 翻滚时长和速度不一样，但是无敌时间应该是固定的，不可能整个翻滚都是无敌的
     */
    @Getter
    private float elapsedTime;
    private Vector3 dodgeVelocity;


    /**
     * 判断当前是否处于翻滚状态
     */
    public boolean isDodging(){
        if(stateMachine == null) return false;
        return Objects.equals(stateMachine.getState().getId(), STATE_DODGE);
    }

    public void dodge(){
        stateMachine.sendEvent(Mono.just(MessageBuilder
                .withPayload(CharacterDodgeView.EVENT_DODGE).build())).subscribe();
    }

    @Override
    public void update() {
        if(stateMachine == null){
            return;
        }
        State<String, String> state = stateMachine.getState();
        if(state ==null){
            return;
        }
        String s = state.getId();
        if(Objects.equals(s, STATE_DODGE)){
            log.info("state={}, elapsedTime={}, velocity={}",STATE_DODGE, elapsedTime,dodgeVelocity);
            GameWorld world = getGameObject().getWorld();
            float dt = world.getDeltaTime();
            elapsedTime += dt;

            if(elapsedTime < dodgeTime){
                characterController.setMoveDirection(dodgeVelocity.scale(dt));
            }else {
                characterController.setMoveDirection(Vector3Impl.zero);
            }

            if(elapsedTime > dodgeTime + stopTime){
                stateMachine.sendEvent(Mono.just(MessageBuilder
                        .withPayload(EVENT_DODGE_END).build())).subscribe();
            }
        }
    }

    @Override
    public void onBuildCharacter(CharacterCreationContext ctx) throws Exception {
        // 似乎只有最后一个listener生效
        StateMachineBuilder.Builder<String, String> stateMachineBuilder = ctx.getStateMachineBuilder();
        // 其他先不说，这里 listener 配置只会最后一个生效
//        stateMachineBuilder.configureConfiguration().withConfiguration().listener(this);

        stateMachineBuilder.configureStates()
                .withStates().state(STATE_DODGE);
        stateMachineBuilder.configureTransitions()
                .withExternal()
                .source(CharacterLocomotionView.STATE_LOCOMOTION)
                .target(STATE_DODGE)
                .event(EVENT_DODGE)
                .and().withExternal()
                .source(STATE_DODGE)
                .target(CharacterLocomotionView.STATE_LOCOMOTION)
                .event(EVENT_DODGE_END);
    }

    @Override
    public void onCharacterInitialized(CharacterInitializationContext context) {
        characterController = getGameObject().getComponent(KinematicCharacterController.class);
        stateMachine = context.getStateMachine();

        // 在这里配置监听者比较好
        stateMachine.addStateListener(this);
    }

    @Override
    public void stateChanged(State<String, String> from, State<String, String> to) {

    }

    @Override
    public void stateEntered(State<String, String> state) {
        String s = state.getId();
        if(Objects.equals(s, STATE_DODGE)){
            elapsedTime = 0;
            processDirection();
        }
    }

    /**
     * 预处理翻滚方向
     */
    private void processDirection(){
        log.info("processDirection, velocity={}", velocity);
        // 将属性值加载成状态值
        dodgeVelocity = new Vector3Impl(velocity.getX(), 0, velocity.getY());
        Transform transform = getGameObject().getTransform();

        if (dodgeVelocity.magnitude() < 0.001f)
        {
            dodgeVelocity = Vector3Impl.zero;
            return;
        }

        var forward = transform.forward();
        var angleF = Vector3Utils.angle(forward, dodgeVelocity);
        if (Math.abs(angleF) < DIRECTION_ERROR) // 与四向角度小于误差值就直接简化为到四向的翻滚
        {
            dodgeVelocity = forward.scale(dodgeVelocity.magnitude());
            return;
        }
        var right = transform.right();
        var angleR = Vector3Utils.angle(right, dodgeVelocity);
        if (Math.abs(angleR) < DIRECTION_ERROR) // 与四向角度小于误差值就直接简化为到四向的翻滚
        {
            dodgeVelocity = right.scale(dodgeVelocity.magnitude());
            return;
        }
        var angleL = Vector3Utils.angle(right.scale(-1), dodgeVelocity);
        if (Math.abs(angleL) < DIRECTION_ERROR) // 与四向角度小于误差值就直接简化为到四向的翻滚
        {
            dodgeVelocity = right.scale(-1 * dodgeVelocity.magnitude());
            return;
        }

        if(Math.abs(angleF) < 90) // 偏向前的翻滚直接纠正旋转
        {
            var r = QuaternionImpl.lookRotation(dodgeVelocity, Vector3Impl.up);
            transform.setRotation(r);
        }

        // 向后翻滚直接简化成一个方向
        dodgeVelocity =  forward.scale(-1 * dodgeVelocity.magnitude());
    }

    @Override
    public void stateExited(State<String, String> state) {

    }

    @Override
    public void eventNotAccepted(Message<String> event) {

    }

    @Override
    public void transition(Transition<String, String> transition) {

    }

    @Override
    public void transitionStarted(Transition<String, String> transition) {

    }

    @Override
    public void transitionEnded(Transition<String, String> transition) {

    }

    @Override
    public void stateMachineStarted(StateMachine<String, String> stateMachine) {

    }

    @Override
    public void stateMachineStopped(StateMachine<String, String> stateMachine) {

    }

    @Override
    public void stateMachineError(StateMachine<String, String> stateMachine, Exception exception) {

    }

    @Override
    public void extendedStateChanged(Object key, Object value) {

    }

    @Override
    public void stateContext(StateContext<String, String> stateContext) {

    }
}
