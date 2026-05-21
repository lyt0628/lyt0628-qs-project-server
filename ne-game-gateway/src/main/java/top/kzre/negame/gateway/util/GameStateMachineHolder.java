package top.kzre.negame.gateway.util;

import icu.lyt0628.qs.core.ComponentBase;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.statemachine.StateMachine;
import top.kzre.negame.gateway.config.ClientEvent;
import top.kzre.negame.gateway.config.ClientState;


@RequiredArgsConstructor
@Getter
public class GameStateMachineHolder extends ComponentBase {
    private final StateMachine<ClientState, ClientEvent> stateMachine;
}
