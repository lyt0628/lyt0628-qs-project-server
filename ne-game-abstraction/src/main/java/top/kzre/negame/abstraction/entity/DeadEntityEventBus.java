package top.kzre.negame.abstraction.entity;

import reactor.core.publisher.Flux;
import top.kzre.neframework.core.ContextEvent;
import top.kzre.negame.abstraction.entity.event.DeadEntityEvent;

/**
 * 基本上怪物死亡后，标记不再生成。
 * 但也有其他的，所以bus实现
 */
public interface DeadEntityEventBus {
    Flux<ContextEvent<DeadEntityEvent>> deadEntityEvents();

    void push(ContextEvent<DeadEntityEvent> contextEvent);
}
