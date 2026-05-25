package top.kzre.negame.world.domain.genericcharacter;

import icu.lyt0628.physics.api.math.Vector3;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.ExtendedState;
import org.springframework.statemachine.StateContext;
import org.springframework.stereotype.Component;
import top.kzre.neframework.engine.GameWorld;
import top.kzre.neframework.engine.KinematicCharacterController;

@Slf4j
@Component
public class GenericCharacterLocomotionExecutor {
    private ExtendedState extendedState;
    private boolean firstUpdateLogged = false; // 避免重复日志

    public void enter(StateContext<GenericCharacterState, GenericCharacterEvent> stateContext) {
        extendedState = stateContext.getExtendedState();
        log.info("[Locomotion] Entered locomotion state, stateMachine={}, event={}",
                stateContext.getStateMachine().getId(), stateContext.getEvent());
    }

    public void update() {
        if (extendedState == null) {
            log.warn("[Locomotion] update() called but extendedState is null");
            return;
        }

        if (extendedState.getVariables().containsKey(StateMachineExtendedStateKeys.KINEMATIC_CHARACTER_CONTROLLER)) {
            KinematicCharacterController kcc = (KinematicCharacterController) extendedState
                    .getVariables().get(StateMachineExtendedStateKeys.KINEMATIC_CHARACTER_CONTROLLER);
            kcc.setMoveDirection(Vector3.zero);
            GameWorld world = kcc.getGameObject().getWorld();
            float dt = world.getDeltaTime();

            // 每帧详细日志使用 trace 级别，避免生产环境刷屏
            if (log.isTraceEnabled()) {
                log.trace("[Locomotion] Simulating: entityId={}, dt={}, pos={}",
                        kcc.getGameObject().getId(), dt, kcc.getGameObject().getTransform().getPosition());
            }

            kcc.simulate(dt);

            // 首次成功执行或出现异常时输出 info 日志
            if (!firstUpdateLogged) {
                log.info("[Locomotion] First successful simulation: entityId={}, dt={}",
                        kcc.getGameObject().getId(), dt);
                firstUpdateLogged = true;
            }
        } else {
            // KCC 尚未初始化，仅首次警告
            if (!firstUpdateLogged) {
                log.warn("[Locomotion] KCC not found in ExtendedState, maybe not initialized yet");
            }
        }
    }
}