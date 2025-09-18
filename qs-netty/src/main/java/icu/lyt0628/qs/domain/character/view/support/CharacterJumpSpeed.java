package icu.lyt0628.qs.domain.character.view.support;

import icu.lyt0628.qs.core.world.components.ObjectBehaviourBase;
import icu.lyt0628.qs.domain.character.domain.generic.config.factory.CharacterCreationContext;
import icu.lyt0628.qs.domain.character.domain.generic.config.factory.CharacterInitializationContext;
import org.springframework.messaging.Message;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.listener.StateMachineListener;
import org.springframework.statemachine.state.State;
import org.springframework.statemachine.transition.Transition;

public class CharacterJumpSpeed extends ObjectBehaviourBase
        implements BehaviourView, StateMachineListener<String, String> {


    @Override
    public void onBuildCharacter(CharacterCreationContext ctx) throws Exception {

    }

    @Override
    public void onCharacterInitialized(CharacterInitializationContext context) {

    }

    @Override
    public void stateChanged(State<String, String> from, State<String, String> to) {

    }

    @Override
    public void stateEntered(State<String, String> state) {

    }

    @Override
    public void stateExited(State<String, String> state) {

    }

    @Override
    public void eventNotAccepted(Message<String> event) {

    }

    @Override
    public void transition(Transition<String, String> transition) {

    }

    @Override
    public void transitionStarted(Transition<String, String> transition) {

    }

    @Override
    public void transitionEnded(Transition<String, String> transition) {

    }

    @Override
    public void stateMachineStarted(StateMachine<String, String> stateMachine) {

    }

    @Override
    public void stateMachineStopped(StateMachine<String, String> stateMachine) {

    }

    @Override
    public void stateMachineError(StateMachine<String, String> stateMachine, Exception exception) {

    }

    @Override
    public void extendedStateChanged(Object key, Object value) {

    }

    @Override
    public void stateContext(StateContext<String, String> stateContext) {

    }
}
