package icu.lyt0628.qs.domain.character.view.support;


import icu.lyt0628.qs.core.world.components.ObjectBehaviourBase;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.statemachine.StateMachine;

@Getter
@AllArgsConstructor
public class CharacterStateMachineHolder extends ObjectBehaviourBase {
    private StateMachine<String, String> stateMachine;
}
