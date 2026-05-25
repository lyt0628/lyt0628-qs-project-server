package top.kzre.negame.gateway.util;

import icu.lyt0628.qs.core.ComponentBase;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateMachine;
import top.kzre.negame.gateway.config.ClientEvent;
import top.kzre.negame.gateway.config.ClientState;


@Slf4j
@RequiredArgsConstructor
@Getter
public class GameStateMachineHolder extends ComponentBase {
    private final StateMachine<ClientState, ClientEvent> stateMachine;

    @Override
    public void onStart() {
        if (stateMachine != null) {
            stateMachine.startReactively().subscribe(
                    x -> {
                    },
                    ex -> log.error("error when start game state machine.error={}", ex),
                    () -> log.info("start game state machine successfully.")
            );
        }
    }

    @Override
    public void onDestroy() {
        if (stateMachine != null) {
            stateMachine.stopReactively().subscribe(
                    x -> {
                    },
                    ex -> log.error("error when stop game state machine. message={}", ex),
                    () -> log.info("stop game state machine successfully.")
            );
        }
    }
}
