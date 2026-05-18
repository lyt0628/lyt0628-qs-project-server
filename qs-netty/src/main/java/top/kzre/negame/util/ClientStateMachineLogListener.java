package top.kzre.negame.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.messaging.Message;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.listener.StateMachineListenerAdapter;
import org.springframework.statemachine.state.State;
import org.springframework.statemachine.transition.Transition;
import org.springframework.stereotype.Component;
import top.kzre.negame.config.ClientEvent;
import top.kzre.negame.config.ClientState;

@Component
@Slf4j
public class ClientStateMachineLogListener
        extends StateMachineListenerAdapter<ClientState, ClientEvent> {

    @Override
    public void stateChanged(State<ClientState, ClientEvent> from,
                             State<ClientState, ClientEvent> to) {
        log.info("Client state changed: {} -> {}",
                from != null ? from.getId() : "null",
                to != null ? to.getId() : "null");
    }

    @Override
    public void stateEntered(State<ClientState, ClientEvent> state) {
        log.debug("Entered state: {}", state.getId());
    }

    @Override
    public void stateExited(State<ClientState, ClientEvent> state) {
        log.debug("Exited state: {}", state.getId());
    }

    @Override
    public void eventNotAccepted(Message<ClientEvent> event) {
        log.warn("Event not accepted: {}", event.getPayload());
    }

    @Override
    public void transition(Transition<ClientState, ClientEvent> transition) {
        log.debug("Transition: {} -> {} triggered by {}",
                transition.getSource() != null ? transition.getSource().getId() : "none",
                transition.getTarget().getId(),
                transition.getTrigger() != null ? transition.getTrigger().getEvent() : "none");
    }

    @Override
    public void stateMachineError(StateMachine<ClientState, ClientEvent> stateMachine,
                                  Exception exception) {
        log.error("State machine error: {}", exception.getMessage(), exception);
    }
}