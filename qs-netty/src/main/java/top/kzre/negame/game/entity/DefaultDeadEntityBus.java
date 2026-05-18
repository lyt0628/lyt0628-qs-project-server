package top.kzre.negame.game.entity;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import top.kzre.neframework.core.ContextEvent;
import top.kzre.negame.abstraction.entity.DeadEntityEventBus;
import top.kzre.negame.abstraction.entity.event.DeadEntityEvent;

@Service
public class DefaultDeadEntityBus implements DeadEntityEventBus {
    @Override
    public Flux<ContextEvent<DeadEntityEvent>> deadEntityEvents() {
        return null;
    }

    @Override
    public void push(ContextEvent<DeadEntityEvent> contextEvent) {

    }
}
