package icu.lyt0628.qs.domain.character.domain.generic.config.factory;

import lombok.Getter;
import org.springframework.statemachine.StateMachine;

@Getter
public class CharacterInitializationContextImpl
    implements CharacterInitializationContext {
    private final StateMachine<String, String> stateMachine;

    public CharacterInitializationContextImpl(StateMachine<String, String> stateMachine) {
        this.stateMachine = stateMachine;
    }
}
