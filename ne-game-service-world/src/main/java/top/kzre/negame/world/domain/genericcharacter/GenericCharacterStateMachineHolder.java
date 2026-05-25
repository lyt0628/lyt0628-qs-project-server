package top.kzre.negame.world.domain.genericcharacter;

import lombok.AllArgsConstructor;

import org.springframework.statemachine.StateMachine;
import top.kzre.neframework.engine.ObjectBehaviourBase;

@AllArgsConstructor
public class GenericCharacterStateMachineHolder extends ObjectBehaviourBase {
    private final StateMachine<GenericCharacterState, GenericCharacterEvent> stateMachine;
}
