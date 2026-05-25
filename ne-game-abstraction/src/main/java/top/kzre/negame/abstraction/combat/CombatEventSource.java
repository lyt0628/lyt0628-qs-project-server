package top.kzre.negame.abstraction.combat;

import reactor.core.publisher.Flux;
import top.kzre.neframework.core.ContextEvent;
import top.kzre.negame.abstraction.combat.event.DamageEvent;
import top.kzre.negame.abstraction.combat.event.HitEvent;

/**
 * 使用Spring 事件远比定义流来得简单
 */
@Deprecated
public interface CombatEventSource {
    Flux<ContextEvent<HitEvent>> hitEvents();

    Flux<ContextEvent<DamageEvent>> damageEvents();
}
