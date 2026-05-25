package top.kzre.negame.abstraction.combat;

import reactor.core.publisher.Flux;
import top.kzre.neframework.core.ContextEvent;
import top.kzre.negame.abstraction.combat.event.AttackEvent;

public interface AttackEventBus {
    Flux<ContextEvent<AttackEvent>> attackEvents();

    void push(ContextEvent<AttackEvent> contextEvent);
}