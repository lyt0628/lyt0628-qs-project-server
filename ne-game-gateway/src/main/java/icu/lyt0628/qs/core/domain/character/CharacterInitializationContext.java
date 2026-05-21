package icu.lyt0628.qs.core.domain.character;

import org.springframework.statemachine.StateMachine;

public interface CharacterInitializationContext {
    StateMachine<String, String> getStateMachine();
}
