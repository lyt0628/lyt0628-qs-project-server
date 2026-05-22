package top.kzre.negame.world.builder;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import top.kzre.neframework.engine.GameObject;
import top.kzre.neframework.engine.GameWorld;
import top.kzre.negame.world.entity.Entity;

@Slf4j
public class MockEntityBuilder implements EntityBuilder {

    @Override
    public Mono<GameObject> createEntity(EntityContext context) {
        log.info("MockEntityBuilder: creating entity id={}, type={}, prefab={}",
                context.entityId(), context.entityType(), context.prefabPath());
        GameWorld world = context.world();
        return Mono.fromCallable(() -> {
            GameObject go = world.createGameObject();
            if (context.position() != null) {
                go.getTransform().setPosition(context.position());
            }
            if (context.rotation() != null) {
                go.getTransform().setRotation(context.rotation());
            }
            Entity entity = new Entity(context.entityId(), context.entityRid(), context.entityType());
            go.addComponent(entity);
            log.info("MockEntityBuilder: entity created and started id={}", context.entityId());
            return go;
        });
    }
}