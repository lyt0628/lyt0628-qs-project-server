package top.kzre.negame.game.character.entitybuilder;

import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.qs.core.domain.GameEntity;
import icu.lyt0628.qs.core.domain.util.ClientHolder;
import icu.lyt0628.qs.core.domain.util.PrefabUtils;
import icu.lyt0628.qs.repo.PrefabRepo;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.engine.GameObject;
import top.kzre.neframework.engine.GameWorld;


@Component
public class PrefabEntityBuilder implements EntityBuilder {
    private final PrefabRepo prefabRepo;
    private final PrefabUtils prefabUtils;

    public PrefabEntityBuilder(PrefabRepo prefabRepo, PrefabUtils prefabUtils) {
        this.prefabRepo = prefabRepo;
        this.prefabUtils = prefabUtils;
    }

    @Override
    public Mono<GameObject> createEntity(EntityContext meta) {
        String prefabPath = meta.getPrefabPath();
        GameWorld world = meta.getWorld();
        Vector3 position = meta.getPosition();
        Quaternion rotation = meta.getRotation();
        String entityType = meta.getEntityType();
        String entityId = meta.getEntityId();
        String entityRid = meta.getEntityRid();
        Entity client = meta.getClient();
        return prefabRepo.existsById(prefabPath)
                .flatMap(exists -> {
                    if (exists) {
                        return prefabRepo.findById(prefabPath)
                                .flatMap(prefab -> prefabUtils.instantiate(prefab, world));
                    } else {
                        return Mono.just(world.createGameObject());
                    }
                })
                .doOnNext(gameObject -> {
                    gameObject.getTransform().setPosition(position);
                    gameObject.getTransform().setRotation(rotation);
                    GameEntity gameEntity = new GameEntity(entityId, entityRid, entityType);
                    gameObject.addComponent(gameEntity);

                    ClientHolder clientHolder = new ClientHolder(client);
                    gameObject.addComponent(clientHolder);
                });

    }
}
