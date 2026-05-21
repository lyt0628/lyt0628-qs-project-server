package top.kzre.negame.game.combat.service;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;
import top.kzre.neframework.core.ContextEvent;
import top.kzre.negame.abstraction.combat.AttackEventBus;
import top.kzre.negame.abstraction.combat.event.AttackEvent;

/**
 * 攻击事件总线的默认实现，基于 Reactor Sinks 实现多播。
 */
@Service
public class DefaultAttackEventBus implements AttackEventBus {

    private final Sinks.Many<ContextEvent<AttackEvent>> sink = Sinks.many().multicast().onBackpressureBuffer();

    @Override
    public Flux<ContextEvent<AttackEvent>> attackEvents() {
        return sink.asFlux();
    }

    @Override
    public void push(ContextEvent<AttackEvent> event) {
        // 尝试发射，若失败则记录（或可抛出异常）
        sink.tryEmitNext(event);
    }
}