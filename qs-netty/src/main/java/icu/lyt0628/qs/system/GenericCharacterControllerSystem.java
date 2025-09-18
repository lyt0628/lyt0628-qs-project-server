package icu.lyt0628.qs.system;

import icu.lyt0628.physics.api.math.Vector2;
import icu.lyt0628.qs.common.ecs.Entity;
import reactor.core.publisher.Mono;

public interface GenericCharacterControllerSystem {
    Mono<Void> setMoveDirection(Entity client, String entityId, Vector2 moveDir, boolean run);
    Mono<Void> dodge(Entity client, String entityId, Vector2 direction);
}
