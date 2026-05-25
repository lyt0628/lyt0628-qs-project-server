package top.kzre.negame.gateway.world.service;

import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.gateway.config.ClientEvent;
import top.kzre.negame.gateway.config.ClientState;
import top.kzre.negame.gateway.util.GameStateMachineHolder;

import java.util.Objects;

@Service
public class WorldServiceImpl implements WorldService {

    @Override
    public Mono<Void> enterWorld(Entity client) {
        Objects.requireNonNull(client, "client cannot be null.");
        return Mono.defer(() -> {
            GameStateMachineHolder stateMachineHolder = client.requireComponent(GameStateMachineHolder.class);
            StateMachine<ClientState, ClientEvent> stateMachine = stateMachineHolder.getStateMachine();

            return stateMachine.sendEvent(Mono.just(MessageBuilder
                            .withPayload(ClientEvent.TRY_ENTER_WORLD)
                            .build()))
                    .then();
        });
    }

}
