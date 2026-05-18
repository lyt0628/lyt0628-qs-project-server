package icu.lyt0628.qs.core.domain.character;

import lombok.Getter;
import org.springframework.statemachine.config.StateMachineBuilder;

@Getter
public class CharacterCreationContextImpl implements CharacterCreationContext {
    private final StateMachineBuilder.Builder<String, String> stateMachineBuilder;

    public CharacterCreationContextImpl(StateMachineBuilder.Builder<String, String> stateMachineBuilder) {
        this.stateMachineBuilder = stateMachineBuilder;
    }
}
