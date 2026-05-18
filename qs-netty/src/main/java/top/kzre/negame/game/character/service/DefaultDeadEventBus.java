package top.kzre.negame.game.character.service;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;
import top.kzre.neframework.core.ContextEvent;
import top.kzre.negame.abstraction.character.DeadEventBus;
import top.kzre.negame.abstraction.character.event.DeadEvent;

@Service
public class DefaultDeadEventBus implements DeadEventBus {
    private final Sinks.Many<ContextEvent<DeadEvent>> deadEventSink = Sinks.many().multicast().directBestEffort();
    private final Flux<ContextEvent<DeadEvent>> deadEvents;

    public DefaultDeadEventBus() {
        this.deadEvents = deadEventSink.asFlux();
    }

    @Override
    public Flux<ContextEvent<DeadEvent>> deadEvents() {
        return deadEvents;
    }

    @Override
    public void push(ContextEvent<DeadEvent> event) {
        deadEventSink.tryEmitNext(event);
    }
}
