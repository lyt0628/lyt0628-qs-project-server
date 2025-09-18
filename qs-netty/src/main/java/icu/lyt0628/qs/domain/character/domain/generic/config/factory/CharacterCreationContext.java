package icu.lyt0628.qs.domain.character.domain.generic.config.factory;

import org.springframework.statemachine.config.StateMachineBuilder;

public interface CharacterCreationContext {
    StateMachineBuilder.Builder<String, String> getStateMachineBuilder();

}
