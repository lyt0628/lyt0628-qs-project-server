package top.kzre.negame.abstraction.entity;

import reactor.core.publisher.Flux;
import top.kzre.neframework.core.ContextEvent;
import top.kzre.negame.abstraction.entity.event.DespawnEvent;
import top.kzre.negame.abstraction.entity.event.SpawnEvent;

/**
 * 生成消息发布源
 */
public interface SpawnEventSource {
    Flux<ContextEvent<SpawnEvent>> spawnEvents();

    Flux<ContextEvent<DespawnEvent>> despawnEvents();
}
