package icu.lyt0628.qs.domain.agent.controller;

import icu.lyt0628.physics.api.math.Vector2Impl;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.qs.client.player.PlayerCharacterHolderBehaviour;
import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.core.world.components.ObjectBehaviourBase;
import icu.lyt0628.qs.domain.agent.Agent;
import icu.lyt0628.qs.domain.agent.actions.MoveAction;
import icu.lyt0628.qs.domain.character.domain.generic.GenericCharacterController;
import icu.lyt0628.qs.domain.character.domain.generic.GenericCharacterControllerHolder;
import icu.lyt0628.qs.domain.util.ClientHolder;
import org.springframework.context.annotation.Scope;
import org.springframework.messaging.Message;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.statemachine.listener.StateMachineListener;
import org.springframework.statemachine.state.State;
import org.springframework.statemachine.transition.Transition;
import org.springframework.stereotype.Component;

/**
 * Agent 提供黑板模式作为 ai 控制基础，
 * 控制器基于状态机或者是行为树来操作行动，
 * 从而控制决策
 */
@Component
@Scope("prototype")
public class SamuraiAgentController extends ObjectBehaviourBase
// 相较于使用 WithStateMachine，直接实现接口更加安全一点
        implements StateMachineListener<SamuraiAgentState, SamuraiAgentEvent> {

    private final StateMachineFactory<SamuraiAgentState, SamuraiAgentEvent> stateMachine;
    private Agent agent;
    public SamuraiAgentController(StateMachineFactory<SamuraiAgentState, SamuraiAgentEvent> stateMachine) {
        this.stateMachine = stateMachine;
    }

    @Override
    public void start() {
        agent = getGameObject().getComponent(Agent.class);
    }

    @Override
    public void update() {
        // 把 Agent实体 在客户端构建出来之后，就开始设计
        // 设计第一个小怪，目标是3个小怪和1个Boss
        var go = getGameObject();

        // TODO 调用 System 执行更加复杂的行动

        // TODO 更新方法使用 Lua 完成

        // 不应该同步行动，应该同步状态，行动由客户端自己预测决定
//        GenericCharacterControllerSyncProxy controller = go.getComponent(GenericCharacterControllerSyncProxy.class);
        GenericCharacterControllerHolder controllerHolder = go.getComponent(GenericCharacterControllerHolder.class);
        GenericCharacterController controller = controllerHolder.getController();

        ClientHolder clientHolder = getGameObject().getComponent(ClientHolder.class);
        Entity client = clientHolder.getClient();
        // 玩家角色尚未Spawn
        if(!client.containsComponent(PlayerCharacterHolderBehaviour.class)){
            return;
        }
        PlayerCharacterHolderBehaviour playerCharacterHolderBehaviour = client.getComponent(PlayerCharacterHolderBehaviour.class);
        GameObject character = playerCharacterHolderBehaviour.getCharacter();
        if(character == null){
            return;
        }
        Vector3 playerPos = character.getTransform().getPosition();
        Vector3 pos = getGameObject().getTransform().getPosition();
        Vector3 dir2player = playerPos.sub(pos);
        if(dir2player.magnitude() < 3f){
            MoveAction action = new MoveAction(0f, controller, Vector2Impl.zero, false);
            agent.getBrain().addAction(action);
        }else {
            // action 是无状态的，可以复用
            MoveAction action = new MoveAction(0f, controller, new Vector2Impl(dir2player.getX(), dir2player.getZ()).normalized().scale(0.7f), false);
            agent.getBrain().addAction(action);
        }

    }

    @Override
    public void stateChanged(State<SamuraiAgentState, SamuraiAgentEvent> from, State<SamuraiAgentState, SamuraiAgentEvent> to) {

    }

    @Override
    public void stateEntered(State<SamuraiAgentState, SamuraiAgentEvent> state) {

    }

    @Override
    public void stateExited(State<SamuraiAgentState, SamuraiAgentEvent> state) {

    }

    @Override
    public void eventNotAccepted(Message<SamuraiAgentEvent> event) {

    }

    @Override
    public void transition(Transition<SamuraiAgentState, SamuraiAgentEvent> transition) {

    }

    @Override
    public void transitionStarted(Transition<SamuraiAgentState, SamuraiAgentEvent> transition) {

    }

    @Override
    public void transitionEnded(Transition<SamuraiAgentState, SamuraiAgentEvent> transition) {

    }

    @Override
    public void stateMachineStarted(StateMachine<SamuraiAgentState, SamuraiAgentEvent> stateMachine) {

    }

    @Override
    public void stateMachineStopped(StateMachine<SamuraiAgentState, SamuraiAgentEvent> stateMachine) {

    }

    @Override
    public void stateMachineError(StateMachine<SamuraiAgentState, SamuraiAgentEvent> stateMachine, Exception exception) {

    }

    @Override
    public void extendedStateChanged(Object key, Object value) {

    }

    @Override
    public void stateContext(StateContext<SamuraiAgentState, SamuraiAgentEvent> stateContext) {

    }
}
