package icu.lyt0628.qs.domain.character.view.support;

import icu.lyt0628.physics.api.math.Vector2;
import icu.lyt0628.physics.api.math.Vector2Impl;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.math.Vector3Impl;
import icu.lyt0628.qs.core.world.GameWorld;
import icu.lyt0628.qs.core.world.components.KinematicCharacterController;
import icu.lyt0628.qs.core.world.components.ObjectBehaviourBase;
import icu.lyt0628.qs.core.world.components.Transform;
import icu.lyt0628.qs.domain.character.domain.generic.config.factory.CharacterCreationContext;
import icu.lyt0628.qs.domain.character.domain.generic.config.factory.CharacterInitializationContext;
import icu.lyt0628.qs.util.Direction;
import icu.lyt0628.qs.util.VectorUtils;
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
 * 先来往上构思角色控制的层次。
 * 最基本的是 view 层次，提供了最原始的控制 api。不包含复杂的领域，是精细控制的边界
 * 然后是 facade 视图门面，门面对一组 view 进行统一控制
 *
 * 上面两个层级，完成了 能够做什么 的这个任务
 *
 * 再接下来的层级 就要解决 做什么，的领域问题了
 * 比方说，设置 locomotion 的速度
 * [0,1] 的输入区间映射到多少的速度区间呢? 这个速度区间由哪个领域概念决定呢？
 * 鼠标输入的 移动指令要如何映射到 标准输入区间呢?
 * 角色? 装备负重? 敏捷加点? 耐力条?
 * 这是domain 的工作
 */
@Slf4j
@Component
@Scope("prototype")
public class CharacterHitView extends ObjectBehaviourBase
        implements BehaviourView, StateMachineListener<String, String>
{

    public static final String STATE_HIT = "STATE_HIT";
    public static final String EVENT_HIT = "EVENT_HIT";
    public static final String EVENT_HIT_END = "EVENT_HIT_END";

    /**
     * 受击的冲击力方向
     */
    public Vector2 impactDirection = Vector2Impl.zero;
    /**
     * 受击的击退速度
     */
    public float impactSpeed = 1.0f;
    /**
     * 击退的持续时间
     */
    public float impactTime = 0.25f;
    /**
     * 击退后的僵直时间
     */
    public float stopTime = 0.5f;

    private StateMachine<String, String> stateMachine;
    private KinematicCharacterController characterController;

    private float elapsedTime;
    private Direction impactDir;

    public void hit(){
        stateMachine.sendEvent(Mono.just(MessageBuilder
                .withPayload(CharacterHitView.EVENT_HIT).build())).subscribe();
    }

    @Override
    public void onBuildCharacter(CharacterCreationContext ctx) throws Exception {
        StateMachineBuilder.Builder<String, String> stateMachineBuilder = ctx.getStateMachineBuilder();

        stateMachineBuilder.configureStates()
                .withStates().state(STATE_HIT);
        stateMachineBuilder.configureTransitions()
                .withExternal()
                .source(CharacterLocomotionView.STATE_LOCOMOTION)
                .target(STATE_HIT)
                .event(EVENT_HIT)
                .and().withExternal()
                .source(STATE_HIT)
                .target(CharacterLocomotionView.STATE_LOCOMOTION)
                .event(EVENT_HIT_END)
                .and().withExternal()
                .source(STATE_HIT)
                .target(CharacterLocomotionView.STATE_DEAD)
                .event(CharacterLocomotionView.EVENT_DIE);
        // TODO Hit 到翻滚状态，用来取消僵直
    }

    @Override
    public void update() {
        if(stateMachine == null){
            return;
        }

        State<String, String> state = stateMachine.getState();
        if(state == null){
            return;
        }
        String s = state.getId();
        if(Objects.equals(s, STATE_HIT)){
            log.info("on hit state.elapsedTime={}, impactDir={}", elapsedTime, impactDir);
            GameWorld world = getGameObject().getWorld();
            float dt = world.getDeltaTime();
            elapsedTime += dt;

            if(elapsedTime < impactTime){
                Vector3 direction = getImpactDirection();
                log.info("impact direction={}", direction);
                characterController.setMoveDirection(direction.scale(impactSpeed).scale(dt));
            }else {
                characterController.setMoveDirection(Vector3Impl.zero);
            }

            if(elapsedTime > impactTime + stopTime){
                stateMachine.sendEvent(Mono.just(MessageBuilder
                        .withPayload(EVENT_HIT_END).build())).subscribe();
            }
        }
    }

    private Vector3 getImpactDirection() {
        Transform transform = getGameObject().getTransform();
        return switch (impactDir) {
            case FORWARD -> transform.forward();
            case RIGHT -> transform.right();
            case LEFT -> transform.right().scale(-1);
            case null, default -> transform.forward().scale(-1);
        };
    }

    @Override
    public void onCharacterInitialized(CharacterInitializationContext context) {
        stateMachine = context.getStateMachine();
        characterController = getGameObject().getComponent(KinematicCharacterController.class);
        stateMachine.addStateListener(this);
    }

    @Override
    public void stateChanged(State<String, String> from, State<String, String> to) {
    }
    // 为什么没有被调用，这个方法
    @Override
    public void stateEntered(State<String, String> state) {
        String s = state.getId();
        if(Objects.equals(s, STATE_HIT)){
            elapsedTime = 0;
            processImpactDirection();
        }
    }

    /**
     * 预处理受击方向，简化成简单的前后左右
     */
    private void processImpactDirection(){
        log.info("impactDirection={}", impactDirection);

        if(impactDirection.magnitude() < 0.001f){
            // 默认向后方的冲击
            impactDir = Direction.BACK;
            return;
        }

        Transform transform = getGameObject().getTransform();

        Vector3 localDirection = new Vector3Impl(impactDirection.getX(), 0, impactDirection.getY());
        localDirection = transform.inverseTransformDirection(localDirection);
        impactDir = VectorUtils.findMainDirection(localDirection);
    }



    @Override
    public void stateExited(State<String, String> state) {
        String s = state.getId();
        log.info(s);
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
