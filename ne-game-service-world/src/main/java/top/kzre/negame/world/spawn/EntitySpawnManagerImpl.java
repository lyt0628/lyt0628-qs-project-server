package top.kzre.negame.world.spawn;

import icu.lyt0628.physics.api.math.Vector3;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.neframework.engine.GameObject;
import top.kzre.neframework.engine.GameWorld;
import top.kzre.negame.world.builder.EntityBuilder;
import top.kzre.negame.world.builder.EntityContext;
import top.kzre.negame.world.entity.Entity;
import top.kzre.negame.world.entity.EntityManager;
import top.kzre.negame.world.entity.WorldAttributes;
import top.kzre.negame.world.world.WorldThreadScheduler;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class EntitySpawnManagerImpl implements EntitySpawnManager {

    private final GameWorld world;
    private final EntityManager entityManager;
    private final EntityBuilder builderDispatcher;
    private final WorldThreadScheduler worldScheduler;
    private final SpawnSource activeSource;      // 已包含过滤层或组合层的外部源

    public EntitySpawnManagerImpl(GameWorld world,
                                  EntityBuilder builderDispatcher,
                                  SpawnSource activeSource) {
        this.world = world;
        this.entityManager = world.attr(WorldAttributes.ENTITY_MANAGER_KEY)
                .get().orElseThrow(() -> new IllegalStateException("EntityManager not set"));
        this.worldScheduler = world.attr(WorldAttributes.WORLD_SCHEDULER_KEY)
                .get().orElseThrow(() -> new IllegalStateException("WorldScheduler not set"));
        this.builderDispatcher = builderDispatcher;
        this.activeSource = activeSource;
    }

    @Override
    public void flush(List<Vector3> concernPositions) {
        SpawnContext ctx = new SpawnContextImpl(concernPositions);
        if (!activeSource.isDirty(ctx)) {
            log.debug("spawn source is clean. skip spawn check.");
            return;
        }
        activeSource.query(ctx)
                .publishOn(worldScheduler)
                .subscribe(this::handleSpawnResult,
                        e -> log.error("Spawn query error", e));
    }

    @Override
    public Mono<Void> flushAsync(List<Vector3> concernPositions) {
        SpawnContext ctx = new SpawnContextImpl(concernPositions);
        if (!activeSource.isDirty(ctx)) {
            log.debug("spawn source is clean. skip spawn check.");
            return Mono.empty();
        }
        log.info("do flushAsync");
        return activeSource.query(ctx)
                .publishOn(worldScheduler)
                .doOnNext(result -> log.info("flushAsync: got SpawnResult, spawns={}, despawns={}",
                        result.spawns().size(), result.despawns().size()))
                .flatMapMany(result -> {
                    Flux<Void> destroys = Flux.fromIterable(result.despawns())
                            .flatMap(id -> {
                                unregisterEntity(id);
                                return Mono.empty();
                            });
                    List<Mono<Void>> spawnMonos = result.spawns().stream()
                            .filter(t -> !entityManager.existsByEntityId(t.getEntityId()))
                            .map(task -> {
                                EntityContext c = new EntityContext(
                                        task.getEntityId(), task.getEntityRid(), task.getEntityType(),
                                        world, task.getPrefabPath(), task.getPosition(), task.getRotation());
                                return builderDispatcher.createEntity(c)
                                        .doOnNext(go -> log.info("Entity created: entityId={}", go.getId()))
                                        .publishOn(worldScheduler)
                                        .doOnNext(this::registerEntity)
                                        .doOnError(e -> log.error("Failed to create entity {}: {}", task.getEntityId(), e.getMessage()))
                                        .onErrorResume(e -> Mono.empty())  // 跳过失败实体
                                        .then();
                            })
                            .collect(Collectors.toList());
                    return destroys.thenMany(Mono.when(spawnMonos));
                })
                .then();
    }

    private void handleSpawnResult(SpawnResult result) {
        log.info("handleSpawnResult: spawns={}, despawns={}",
                result.spawns().size(), result.despawns().size());

        // 销毁实体前先注销
        for (String id : result.despawns()) {
            unregisterEntity(id);
        }
        for (SpawnTask task : result.spawns()) {
            log.info("Creating entity from task: entityId={}, type={}", task.getEntityId(), task.getEntityType());
            if (entityManager.existsByEntityId(task.getEntityId())) continue;
            EntityContext ctx = new EntityContext(
                    task.getEntityId(), task.getEntityRid(), task.getEntityType(),
                    world, task.getPrefabPath(), task.getPosition(), task.getRotation());
            builderDispatcher.createEntity(ctx)
                    .doOnNext(this::registerEntity)
                    .subscribe(go -> {
                    }, err -> log.error("Create entity failed: {}", task.getEntityId(), err));
        }
    }

    private void unregisterEntity(String id) {
        var go = entityManager.unregister(id);  // 确保业务索引移除
        if (go != null) {
            go.destroy();
        }
    }

    private void registerEntity(GameObject gameObject) {
        gameObject.start();
        Entity entity = gameObject.requireComponent(Entity.class);
        entityManager.register(entity);
    }

    @Override
    public void reset() {
        if (!worldScheduler.isWorldThread()) {
            worldScheduler.schedule(this::reset);
            return;
        }
        // 重置委托给外部源（如果外部源是 FilteredEntitySpawnSource，则清空死实体列表）
        if (activeSource instanceof FilteredEntitySpawnSource) {
            ((FilteredEntitySpawnSource) activeSource).reset();
        } // 否则可根据需要扩展
    }

    @Override
    public void destroyAllEntities() {
        if (!worldScheduler.isWorldThread()) {
            worldScheduler.schedule(this::destroyAllEntities);
            return;
        }
        Set<String> ids = entityManager.allEntityIds();
        for (String id : ids) {
            unregisterEntity(id);
        }
    }

    @Override
    public void addSpawnSource(SpawnSource source) {
        // 如果 activeSource 是 LayeredSpawnSource，则添加到内层；否则不支持动态添加（可扩展）
        throw new UnsupportedOperationException("Dynamic source addition not supported in current configuration");
    }

    @Override
    public void removeSpawnSource(SpawnSource source) {
        throw new UnsupportedOperationException("Dynamic source removal not supported");
    }
}