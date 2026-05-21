package top.kzre.negame.world.spawn;

import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.QuaternionImpl;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.math.Vector3Impl;
import icu.lyt0628.qs.constant.Messages;
import icu.lyt0628.qs.core.ComponentBase;

import top.kzre.negame.world.component.GameWorldHolder;
import top.kzre.negame.world.component.MessagerHolder;
import icu.lyt0628.qs.core.client.ecs.GameSystemManager;
import icu.lyt0628.qs.core.client.ecs.GameSystemManagerComponent;
import icu.lyt0628.qs.core.domain.GameEntity;
import icu.lyt0628.qs.core.util.messager.DefaultMessager;
import icu.lyt0628.qs.proto.msg.entity.v2.DespawnNotify;
import org.springframework.context.ApplicationContext;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.envelope.RegisteredRequestSender;
import top.kzre.negame.game.character.entitybuilder.EntityBuilderDispatcher;
import top.kzre.negame.game.character.entitybuilder.EntityContextImpl;
import icu.lyt0628.qs.core.util.messager.Messager;
import top.kzre.neframework.engine.GameObject;
import top.kzre.neframework.engine.GameWorld;
import io.netty.channel.EventLoop;
import io.netty.util.concurrent.ScheduledFuture;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.negame.gateway.util.ConnectionHolder;
import top.kzre.negame.gateway.util.RequestSenderHolder;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Component
@Scope("prototype")
public class SpawnServiceImpl extends ComponentBase implements SpawnService, EntityManager {

    private GameSystemManager systemManager;

    private final HashSet<String> entityRids = new HashSet<>();
    private final ConcurrentHashMap<String, GameObject> entityMap = new ConcurrentHashMap<>();

    private final LayeredSpawnSource source = new LayeredSpawnSource();

    @Setter
    private Vector3 concernPosition;

    // 使用 Netty EventLoop 调度
    private ScheduledFuture<?> spawnSyncFeature;

    private GameWorld world;
    private Entity client;
    private Messager messager;
    private final ApplicationContext applicationContext;

    private final EntityBuilderDispatcher entityBuilder;
    private final FilteredEntitySpawnSource filteredEntitySpawnSource;

    public SpawnServiceImpl(SpawnConfigSpawnSource spawnConfigSpawnSource,
                            PlayerSpawnSource playerSpawnSource,
                            StorySpawnSource storySpawnSource,
                            QuestStorySpawnSource questStorySpawnSource, ApplicationContext applicationContext,
                            EntityBuilderDispatcher entityBuilder) {
        this.applicationContext = applicationContext;
        this.entityBuilder = entityBuilder;
        concernPosition = Vector3Impl.zero;

        filteredEntitySpawnSource = new FilteredEntitySpawnSource();
        filteredEntitySpawnSource.addSpawnSource(spawnConfigSpawnSource);

        source.register(filteredEntitySpawnSource);
        source.register(playerSpawnSource);
        source.register(storySpawnSource);
        source.register(questStorySpawnSource);
    }

    @Override
    public void onStart() {
        client = getEntity();
        systemManager = client.getOrAddComponent(GameSystemManagerComponent.class,
                () -> new GameSystemManagerComponent(applicationContext));

        world = client.requireComponent(GameWorldHolder.class).getWorld();
        messager = client.getOrAddComponent(MessagerHolder.class,
                () -> new MessagerHolder(new DefaultMessager())).getMessager();

        messager.addListener(Messages.MESSAGE_COMBATER_DIE, this::onEntityDie);
    }

    private void onEntityDie(String killed, String killer) {
        filteredEntitySpawnSource.addDeadEntityId(killed);
    }

    @Override
    public void onEnable() {
        ConnectionHolder connectionHolder = getEntity().requireComponent(ConnectionHolder.class);
        if (connectionHolder == null) {
            throw new IllegalStateException("ConnectionHolder not found");
        }
        EventLoop eventLoop = connectionHolder.getChannelHandlerContext().channel().eventLoop();

        long syncIntervalMs = 2000; // 可配置
        spawnSyncFeature = eventLoop.scheduleAtFixedRate(() -> {
            try {
                // 使用 block() 确保同步完成，避免异步重叠（因为已在独立线程，阻塞不影响）
                flush().block();
            } catch (Exception e) {
                log.error("Spawn sync error for client {}", client.getId(), e);
            }
        }, 0, syncIntervalMs, TimeUnit.MILLISECONDS);
    }

    @Override
    public void onDisable() {
        if (spawnSyncFeature != null) {
            spawnSyncFeature.cancel(false);
            spawnSyncFeature = null;
        }
    }

    @Override
    public void onDestroy() {
        // 无需关闭调度器（Netty 管理生命周期）
    }

    @Override
    public Mono<Void> flush() {
        SpawnContext context = createSpawnContext(concernPosition);
        if (source.isDirty(context)) {
            return source.query(context)
                    .flatMap(this::handleSpawnAndDespawn)
                    .doOnError(e -> log.error("flush() 执行出错，客户端: {}, 错误: {}", client.getId(),
                            e.getMessage(), e))
                    .onErrorResume(e -> Mono.empty());
        }
        return Mono.empty();
    }

    @Override
    public void reset() {
        filteredEntitySpawnSource.reset();
    }

    @Override
    public Mono<Void> destroyAllEntities() {
        return Mono.fromCallable(() -> new ArrayList<>(entityMap.keySet()))
                .flatMap(this::notifyClientDespawnEntity)
                .doOnSuccess(v -> {
                    entityMap.clear();
                    entityRids.clear();
                })
                .then();
    }

    @Override
    public void addSpawnSource(SpawnSource source) {
        // 通过构造器注册，保留为空
    }

    @Override
    public void removeSpawnSource(SpawnSource source) {
        // 通过构造器注册，保留为空
    }

    private Mono<Void> handleSpawnAndDespawn(SpawnResult result) {
        List<SpawnTask> spawnTasks = result.spawns();
        List<String> despawnRids = result.despawns();

        log.info("处理实体刷新: {} 个待生成, {} 个待销毁(by rid)", spawnTasks.size(), despawnRids.size());

        Set<String> despawnEntityIds = new HashSet<>();
        if (!despawnRids.isEmpty()) {
            for (GameObject go : entityMap.values()) {
                GameEntity gameEntity = go.requireComponent(GameEntity.class);
                if (gameEntity != null && despawnRids.contains(gameEntity.getEntityRid())) {
                    despawnEntityIds.add(gameEntity.getEntityId());
                }
            }
            log.info("通过 rid 匹配到 {} 个待销毁实体: {}", despawnEntityIds.size(), despawnEntityIds);
        }

        Set<String> newEntityIds = spawnTasks.stream()
                .map(SpawnTask::getEntityId)
                .collect(Collectors.toSet());

        Set<String> existingEntityIds = entityMap.keySet();
        List<String> toDespawnIds = existingEntityIds.stream()
                .filter(id -> !newEntityIds.contains(id) || despawnEntityIds.contains(id))
                .collect(Collectors.toList());

        if (!toDespawnIds.isEmpty()) {
            log.info("将要销毁实体: {}", toDespawnIds);
        }

        Mono<Void> despawnMono = notifyClientDespawnEntity(toDespawnIds)
                .doOnSuccess(ignore -> {
                    toDespawnIds.forEach(this::removeGameEntity);
                    if (!toDespawnIds.isEmpty()) {
                        log.info("已销毁实体: {}", toDespawnIds);
                    }
                });

        List<SpawnTask> toSpawnTasks = spawnTasks.stream()
                .filter(task -> {
                    boolean exists = existingEntityIds.contains(task.getEntityId())
                            || entityRids.contains(task.getEntityRid());
                    if (exists) {
                        log.debug("跳过已存在的实体: entityId={}, rid={}", task.getEntityId(), task.getEntityRid());
                    }
                    return !exists;
                })
                .collect(Collectors.toList());

        if (toSpawnTasks.isEmpty()) {
            log.debug("没有需要新生成的实体");
            return despawnMono;
        }

        log.info("将要生成 {} 个实体", toSpawnTasks.size());
        Mono<Void> spawnMono = Flux.fromIterable(toSpawnTasks)
                .concatMap(this::processSpawnTask)
                .then()
                .doOnSuccess(v -> log.info("实体生成完毕"));

        return despawnMono.then(spawnMono);
    }

    private Mono<Void> processSpawnTask(SpawnTask spawnTask) {
        String entityId = spawnTask.getEntityId();
        String entityRid = spawnTask.getEntityRid();
        entityRids.add(entityRid);

        if (existsEntity(entityId)) {
            return Mono.empty();
        }

        Vector3 position = spawnTask.getPosition();
        Quaternion rotation = spawnTask.getRotation();

        return entityBuilder.createEntity(new EntityContextImpl(
                        entityId,
                        entityRid,
                        spawnTask.getEntityType(),
                        client,
                        world,
                        spawnTask.getPrefabPath(),
                        new Vector3Impl(position.getX(), position.getY(), position.getZ()),
                        new QuaternionImpl(rotation.getX(), rotation.getY(), rotation.getZ(), rotation.getW())))
                .doOnNext(gameObject -> {
                    gameObject.start();
                    addGameEntity(gameObject);
                })
                .then(notifyClientSpawnEntity(spawnTask));
    }

    private Mono<Void> notifyClientSpawnEntity(SpawnTask entity) {
        RegisteredRequestSender sender = client.requireComponent(RequestSenderHolder.class).getSender();

        var build = top.kzre.negame.messages.model.entity.v1.EntitySnapshot.newBuilder()
                .setEntityId(entity.getEntityId())
                .setEntityRid(entity.getEntityRid())
                .setPrefab(entity.getPrefabPath())
                .build();

        var notify = top.kzre.negame.messages.msg.entity.v1.SpawnNotify.newBuilder()
                .setEntity(build)
                .build();

        return sender.send(notify)
                .doOnSuccess(v -> log.debug("SpawnNotify 发送成功: entityId={}", entity.getEntityId()))
                .doOnError(e -> log.warn("SpawnNotify 发送失败: entityId={}, 错误: {}", entity.getEntityId(),
                        e.getMessage()))
                .onErrorResume(e -> Mono.empty())
                .then();
    }

    private Mono<Void> notifyClientDespawnEntity(Collection<String> entityIds) {
        RegisteredRequestSender sender = client.requireComponent(RequestSenderHolder.class).getSender();
        return Flux.fromIterable(entityIds)
                .flatMap(entityId -> sender.send(DespawnNotify.newBuilder()
                                .setEntityId(entityId)
                                .build())
                        .doOnError(e -> log.warn("DespawnNotify 发送失败: entityId={}, 错误: {}", entityId,
                                e.getMessage()))
                        .onErrorResume(e -> Mono.empty()))
                .then();
    }

    private SpawnContextImpl createSpawnContext(Vector3 concernPosition) {
        return new SpawnContextImpl(concernPosition, client);
    }

    private void addGameEntity(GameObject gameObject) {
        GameEntity entity = gameObject.requireComponent(GameEntity.class);
        entityMap.put(entity.getEntityId(), gameObject);
        systemManager.createEntity(entity.getEntityId());
    }

    private void removeGameEntity(String entityId) {
        GameObject gameObject = entityMap.remove(entityId);
        if (gameObject != null) {
            GameEntity entity = gameObject.requireComponent(GameEntity.class);
            entityRids.remove(entity.getEntityRid());
            systemManager.destroyEntity(entityId);
        }
    }

    @Override
    public boolean existsEntity(String entityId) {
        return entityMap.containsKey(entityId);
    }

    @Override
    public GameEntity getGameEntity(String entryId) {
        return entityMap.get(entryId).requireComponent(GameEntity.class);
    }

    @Override
    public GameObject getEntityx(String entityId) {
        return entityMap.get(entityId);
    }

    @Override
    public Optional<GameObject> getEntity(String entityId) {
        return Optional.ofNullable(entityMap.get(entityId));
    }
}