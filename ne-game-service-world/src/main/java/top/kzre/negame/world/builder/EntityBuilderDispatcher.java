package top.kzre.negame.world.builder;

import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import top.kzre.neframework.engine.GameObject;

@Component
public class EntityBuilderDispatcher implements EntityBuilder{
    @Override
    public Mono<GameObject> createEntity(EntityContext context) {
        return null;
    }
}
