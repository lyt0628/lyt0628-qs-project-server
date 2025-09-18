package icu.lyt0628.qs.domain.character.view.support;

import icu.lyt0628.qs.core.world.components.KinematicCharacterController;
import icu.lyt0628.qs.core.world.components.Transform;
import icu.lyt0628.qs.domain.GameEntity;
import org.springframework.statemachine.StateMachine;

/**
 * 空对象模式，空行为模组
 */
public class UnitBehaviourModule extends BehaviourModule{
    protected UnitBehaviourModule(GameEntity entity, Transform transform, KinematicCharacterController characterController, StateMachine<String, String> stateMachine, BehaviourModuleProvider moduleProvider) {
        super(entity, transform, characterController, stateMachine, moduleProvider);
    }
}
