package icu.lyt0628.qs.core.domain.character.support;

import icu.lyt0628.qs.core.domain.GameEntity;
import org.springframework.statemachine.StateMachine;
import top.kzre.neframework.engine.GameWorld;
import top.kzre.neframework.engine.KinematicCharacterController;
import top.kzre.neframework.engine.Transform;

/**
 * 空对象模式，空行为模组
 */
public class UnitBehaviourModule extends BehaviourModule {
    protected UnitBehaviourModule(GameEntity entity, Transform transform, KinematicCharacterController characterController, StateMachine<String, String> stateMachine, BehaviourExtensionView moduleProvider, GameWorld world) {
        super(entity, transform, characterController, stateMachine, moduleProvider, world);
    }

    @Override
    public void setContext(Object context) {

    }
}
