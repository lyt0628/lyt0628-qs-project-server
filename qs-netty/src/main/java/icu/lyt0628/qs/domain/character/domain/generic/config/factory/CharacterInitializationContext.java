package icu.lyt0628.qs.domain.character.domain.generic.config.factory;

import org.springframework.statemachine.StateMachine;

public interface CharacterInitializationContext {
    StateMachine<String, String> getStateMachine();
}
