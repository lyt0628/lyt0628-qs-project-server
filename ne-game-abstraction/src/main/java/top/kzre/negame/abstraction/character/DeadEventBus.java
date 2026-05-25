package top.kzre.negame.abstraction.character;

import reactor.core.publisher.Flux;
import top.kzre.neframework.core.ContextEvent;
import top.kzre.negame.abstraction.character.event.DeadEvent;

public interface DeadEventBus {
    Flux<ContextEvent<DeadEvent>> deadEvents();

    void push(ContextEvent<DeadEvent> event);
}
