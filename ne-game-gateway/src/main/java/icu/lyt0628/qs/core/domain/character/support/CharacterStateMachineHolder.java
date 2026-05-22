package icu.lyt0628.qs.core.domain.character.support;


import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.statemachine.StateMachine;
import top.kzre.neframework.engine.ObjectBehaviourBase;

@Getter
@AllArgsConstructor
public class CharacterStateMachineHolder extends ObjectBehaviourBase {
    private StateMachine<String, String> stateMachine;
}
