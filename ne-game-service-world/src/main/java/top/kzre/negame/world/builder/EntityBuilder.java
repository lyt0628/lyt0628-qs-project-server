package top.kzre.negame.world.builder;

import reactor.core.publisher.Mono;
import top.kzre.neframework.engine.GameObject;

public interface EntityBuilder {
    Mono<GameObject> createEntity(EntityContext context);
}
