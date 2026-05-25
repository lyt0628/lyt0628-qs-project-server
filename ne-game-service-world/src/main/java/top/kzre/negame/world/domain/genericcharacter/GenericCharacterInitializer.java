package top.kzre.negame.world.domain.genericcharacter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.ExtendedState;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.stereotype.Component;
import top.kzre.neframework.engine.GameObject;
import top.kzre.neframework.engine.KinematicCharacterController;

@Slf4j
@Component
public class GenericCharacterInitializer {
    private final StateMachineFactory<GenericCharacterState, GenericCharacterEvent> stateMachineFactory;

    public GenericCharacterInitializer(StateMachineFactory<GenericCharacterState, GenericCharacterEvent> stateMachineFactory) {
        this.stateMachineFactory = stateMachineFactory;
    }

    public void initialize(GameObject go) {
        log.info("开始初始化游戏对象的状态机，对象ID: {}", go.getId());

        StateMachine<GenericCharacterState, GenericCharacterEvent> sm = stateMachineFactory.getStateMachine();
        log.debug("获取状态机实例: {}", sm);

        ExtendedState extendedState = sm.getExtendedState();
        extendedState.getVariables().put(
                StateMachineExtendedStateKeys.KINEMATIC_CHARACTER_CONTROLLER,
                go.getOrAddComponent(KinematicCharacterController.class, KinematicCharacterController::new)
        );
        extendedState.getVariables().put(
                StateMachineExtendedStateKeys.WORLD,
                go.getWorld()
        );
        log.debug("已将 KinematicCharacterController 存储到扩展状态");

        go.addComponent(new GenericCharacterStateMachineHolder(sm));
        go.addComponent(new KinematicCharacterControllerDriver());
        log.debug("已将状态机持有者组件添加到游戏对象");

        sm.startReactively().subscribe();
        log.info("状态机已启动，对象ID: {}", go.getId());
    }
}