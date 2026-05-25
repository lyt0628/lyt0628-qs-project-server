package top.kzre.negame.world.builder;

import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import top.kzre.neframework.engine.GameObject;
import top.kzre.negame.world.domain.genericcharacter.GenericCharacterInitializer;



@Component
public final class GenericCharacterEntityBuilder implements EntityBuilder {
    private final EntityBuilder prefabEntityBuilder;
    private final GenericCharacterInitializer genericCharacterInitializer;

    public GenericCharacterEntityBuilder(PrefabEntityBuilder prefabEntityBuilder, GenericCharacterInitializer genericCharacterInitializer) {
        this.prefabEntityBuilder = prefabEntityBuilder;
        this.genericCharacterInitializer = genericCharacterInitializer;
    }


    @Override
    public Mono<GameObject> createEntity(EntityContext context) {
        return prefabEntityBuilder.createEntity(context)
                .doOnNext(genericCharacterInitializer::initialize);
    }
}
