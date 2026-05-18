package top.kzre.negame.abstraction.world;

import reactor.core.publisher.Flux;
import top.kzre.neframework.core.ContextEvent;
import top.kzre.negame.abstraction.world.event.RespawnWorldEvent;

public interface RespawnWorldEventSource {
    Flux<ContextEvent<RespawnWorldEvent>> respawnWorldEvents();
}
