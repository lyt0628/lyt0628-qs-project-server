package icu.lyt0628.qs.core.domain.character;

import org.springframework.statemachine.config.StateMachineBuilder;

public interface CharacterCreationContext {
    StateMachineBuilder.Builder<String, String> getStateMachineBuilder();

}
