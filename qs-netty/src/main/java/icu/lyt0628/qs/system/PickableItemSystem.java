package icu.lyt0628.qs.system;

import icu.lyt0628.qs.common.ecs.Entity;
import reactor.core.publisher.Mono;

public interface PickableItemSystem {
    Mono<Void> pickup(Entity client, String entityId);
}
