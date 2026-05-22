package icu.lyt0628.qs.core.domain.character.support;

import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector2Interface;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.util.QuaternionUtils;
import icu.lyt0628.qs.constant.Constants;
import icu.lyt0628.qs.core.domain.character.CharacterCreationContext;
import icu.lyt0628.qs.core.domain.character.CharacterInitializationContext;
import lombok.Getter;
import lombok.Setter;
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
import top.kzre.neframework.engine.GameWorld;
import top.kzre.neframework.engine.KinematicCharacterController;
import top.kzre.neframework.engine.ObjectBehaviourBase;
import top.kzre.neframework.engine.Transform;

import java.util.Objects;

/**
 * 一般移动状态。
 * 控制移动方向和朝向。
 * 支持锁定模式。
 *
 * TODO 将死亡状态分离出来
 */
@Slf4j
@Component
@Scope("prototype")
public class CharacterLocomotionView extends ObjectBehaviourBase
        implements BehaviourView, StateMachineListener<String, String>
{
    private static final float TURN_SPEED = 10f;
    /**
     * 一般控制状态
     */
    public static final String STATE_LOCOMOTION = "STATE_LOCOMOTION";
    /**
     * 死亡状态
     */
    public static final String STATE_DEAD = "STATE_DEAD";
    ///  FSM 事件
    public static final String EVENT_DIE = "EVENT_DIE";
    public static final String EVENT_RELIVE = "EVENT_RELIVE";

    @Setter
    @Getter
    protected Vector2Interface moveVelocity;
    /**
     * 锁定目标
     */
    public Transform lockTarget;



    /**
     * 是否正在锁定状态中
     */
    public boolean isAimLocking(){
        return lockTarget != null;
    }



    ///  States
    private StateMachine<String, String> stateMachine;

    private Transform transform;


    private KinematicCharacterController characterController;


    /// Component Lifecycles //////////////////////////////////////////////////////
    @Override
    public void start() {
        transform = getGameObject().getTransform();
        characterController = getGameObject().requireComponent(KinematicCharacterController.class);
    }

    public void die(){
        stateMachine.sendEvent(Mono.just(MessageBuilder
                .withPayload(CharacterLocomotionView.EVENT_DIE).build())).subscribe();
    }

    public boolean isDead(){
        String s = stateMachine.getState().getId();
        return Objects.equals(s, CharacterLocomotionView.STATE_DEAD);
    }

    @Override
    public void update() {
        // 检查状态
        if(stateMachine == null || stateMachine.getState() == null || characterController == null){
            return;
        }
        var s = stateMachine.getState().getId();
        if (Objects.equals(s, STATE_LOCOMOTION)) {
            handleLocomotionStateUpdate();
        }

    }

    private void handleLocomotionStateUpdate() {
        // 外部控制情况下不允许移动
        if (moveVelocity != null ) {
            GameWorld world = getGameObject().getWorld();
            float dt = world.getDeltaTime();
            // 移动控制
            updateTranslation(dt);
            if (isAimLocking()) {
                updateRotationAimLock();
            } else {
                updateRotation(dt);
            }

        } else {
            characterController.setMoveDirection(Vector3.zero);
        }


    }

    /**
     * 锁定状态下永远朝向目标
     */
    private void updateRotationAimLock(){
        // TODO
    }

    /**
     * 一般情况下，旋转随着移动方向改变
     */
    private void updateRotation(float dt) {
        // 修正旋转计算：只根据水平移动方向旋转角色，且只绕Y轴旋转
        Vector3 moveDirection3D = new Vector3(moveVelocity.getX(), 0, moveVelocity.getY());
        if (moveDirection3D.magnitude() > Constants.SIMD_EPSILON) {
            // 计算目标朝向的欧拉角（只绕Y轴）
            Quaternion targetRotation = Quaternion.lookRotation(moveDirection3D, characterController.upAxis);
            Quaternion currentRotation = transform.getRotation();
            // 使用插值平滑旋转
            currentRotation = QuaternionUtils.slerp(currentRotation, targetRotation, Math.min(dt * TURN_SPEED, 1f)); // 转速太慢了
            transform.setRotation(currentRotation);
        }

    }

    private void updateTranslation(float dt) {
        Vector3 moveDirection = new Vector3(this.moveVelocity.getX(), 0, this.moveVelocity.getY());

        characterController.setMoveDirection(moveDirection.scale(dt));
    }

/// End Of Component Lifecycles //////////////////////////////////////////////////////



    /// StateMachine Lifecycles //////////////////////////////////////////////////////

    @Override
    public void stateChanged(State<String, String> from, State<String, String> to) {

    }

    @Override
    public void stateEntered(State<String, String> state) {
        String s = state.getId();
        log.info(s);
        if(Objects.equals(s, STATE_DEAD)){
            characterController.setMoveDirection(Vector3.zero);
        }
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

/// End Of StateMachine Lifecycles //////////////////////////////////////////////////////


    /// Generic Character Client //////////////////////////////////////////////////////


/// End Of Generic Character Client //////////////////////////////////////////////////////




    /// End of Generic Character Context //////////////////////////////////////////////////////

    /// Module Behaviour ////////////////////////////////

    /**
     * 职业系统逻辑才能处理异常
     * 像是系统级别的错误报告，组件级别的错误重试
     * 使用状态机的目的是为了跨组件协作，即便状态分布在不同组件中也能和谐工作
     * 不同组件依靠自己的状态实现完全独立的功能 具体思考一下实现吧
     * 目的是为了无缝地创建不同的视图，多种视图同时工作，并且可以
     * 无缝切换，互不影响。比方说骑乘状态，从骑乘状态死亡
     * 单单从动画来讲就是不一样的，只需要指定始末状态，就能轻松在这些状态中拓展了
     *
     */
    @Override
    public void onBuildCharacter(CharacterCreationContext context) throws Exception {
        // 配置外部状态, 真的有必要使用这么复杂的状态机吗
        StateMachineBuilder.Builder<String, String> stateMachineBuilder = context.getStateMachineBuilder();
        stateMachineBuilder.configureStates()
                .withStates()
                .initial(STATE_LOCOMOTION) // 初始角色为空闲状态
                .state(STATE_LOCOMOTION) // 运动控制
                .state(STATE_DEAD) // 角色死亡状态
        ;
        stateMachineBuilder.configureTransitions()
                .withExternal()
                // 角色死亡
                .source(STATE_LOCOMOTION).target(STATE_DEAD).event(EVENT_DIE)
                .and().withExternal()
                .source(STATE_DEAD).target(STATE_LOCOMOTION).event(EVENT_RELIVE)
                // 行为拓展
                // locomotion->extension
                .and().withExternal()
                .source(STATE_LOCOMOTION)
                .target(BehaviourExtensionView.STATE_BEHAVIOUR_EXTENSION)
                .event(BehaviourExtensionView.EVENT_BEHAVIOUR_EXTENSION_BEGIN_CONTROL)
                // extension->locomotion
                .and().withExternal()
                .source(BehaviourExtensionView.STATE_BEHAVIOUR_EXTENSION)
                .target(STATE_LOCOMOTION)
                .event(STATE_LOCOMOTION);

    }

    @Override
    public void onCharacterInitialized(CharacterInitializationContext context) {
        this.stateMachine = context.getStateMachine();
        stateMachine.addStateListener(this);
    }

}
