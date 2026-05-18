package icu.lyt0628.qs.core.domain.character.support;


import icu.lyt0628.qs.engine.ObjectBehaviourBase;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.statemachine.StateMachine;

@Getter
@AllArgsConstructor
public class CharacterStateMachineHolder extends ObjectBehaviourBase {
    private StateMachine<String, String> stateMachine;
}
