package icu.lyt0628.qs.client.spawn;

import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.math.Vector3Impl;
import icu.lyt0628.qs.api.dto.SpawnEventDto;
import icu.lyt0628.qs.api.event_ack.GameEventFacade;
import icu.lyt0628.qs.api.events.DespawnEvent;
import icu.lyt0628.qs.api.events.SpawnEvent;
import icu.lyt0628.qs.client.loadworld.*;
import icu.lyt0628.qs.common.ecs.ComponentBase;
import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.core.world.GameWorld;
import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.GameEntity;
import icu.lyt0628.qs.domain.entityfactory.EntityContextImpl;
import icu.lyt0628.qs.domain.entityfactory.EntityFactoryDispatcher;
import icu.lyt0628.qs.domain.util.ClientHolder;
import icu.lyt0628.qs.domain.util.PrefabInstantiation;
import icu.lyt0628.qs.repo.PrefabRepo;
import icu.lyt0628.qs.util.ClientEntityUtils;
import io.netty.util.concurrent.ScheduledFuture;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.ListUtils;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;
import java.util.HashSet;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Component that maintain realtime world data for client.
 * 玩家世界是客户端组件，负责同步客户端的世界
 *
 * 服务器和客户端的过程总体应该是同构的，
 * spawn->服务器实体构建->客户端实体构建->客户端实体ACK-> 通知Spawn发布者
 * 这样子服务端调用者就需要两步通知，构建的责任不由它负责
 * 服务端的部分使用 简单注册的方式更好，因为对于服务器，创建实体
 * 本身就是业务核心了，不应该放到 Spawn服务中
 *
 * 把世界模型管理的责任移交到外部组件上
 *
 * 工作中心又回到了最开始的Spawn 实体管理
 *
 * 我们按经典的九宫格方式管理大世界, 把实体管理器的责任也集中过来
 * 实体两个关键属性，id和rid. id 标记了运行时实体，即entityManager 管理的实体.
 * rid， 即记录id，标识了实体的一个快照状态，同步rid 下的 实体 数据是不一样的，
 */
@Slf4j
@Component
@Scope("prototype")
public class SpawnServiceImpl extends ComponentBase
        implements SpawnService, GameEntityManager {
    private GameEventFacade eventFacade;
    /**
     * 被 spawns 的 实体的 rid. 只要新的spawn任务的 rid 不在其中就需要spawn，或重新初始化实体.
     */
    private final HashSet<String> entityRids = new HashSet<>();

    private final ConcurrentHashMap<String, GameEntity> entityMap = new ConcurrentHashMap<>();

    /**
     * Spawn 实体的数据源，这些源头必须自己维护自己的实体
     * SpawnService 维护它们仅仅为了调用SpawnAware 生成周期，
     * 当被 Despawn 后 SpawnService就不再维护了
     */
    private final CompositeSpawnSource source = new CompositeSpawnSource();

    @Setter
    private Vector3 concernPosition;

    /**
     * 世界同步的定时任务,包括 spawn同步和despawn同步两个消息
     */
    private ScheduledFuture<?> spawnSyncFeature;

    private GameWorld world;
    private Entity client;


    private final EntityFactoryDispatcher entityFactory;
    private final PrefabRepo prefabRepo;
    private final PrefabInstantiation prefabInstantiation;

    public SpawnServiceImpl(EnvironmentSpawnSource environmentSpawnSource,
                            PlayerSpawnSource playerSpawnSource,
                            StorySpawnSource storySpawnSource, EntityFactoryDispatcher entityFactory, PrefabRepo prefabRepo, PrefabInstantiation prefabInstantiation){
        this.entityFactory = entityFactory;
        this.prefabRepo = prefabRepo;
        this.prefabInstantiation = prefabInstantiation;
        concernPosition = Vector3Impl.zero;

        // TODO 后置处理器自动注册
        // TODO 实现 AOI 装饰器
        addSpawnSource(environmentSpawnSource);
        addSpawnSource(playerSpawnSource);
        addSpawnSource(storySpawnSource);
    }

    @Override
    public void onStart() {
        // 初始化数据源
        client = getEntity();

        eventFacade = ClientEntityUtils.getEventFacade(client);
        world = ClientEntityUtils.getWorld(client);

        // 注册 世界加载任务
        LoadWorldTaskManager loadWorldTaskManager = client.getComponent(LoadWorldTaskManager.class);
        loadWorldTaskManager.registerTask(new LoadWorldTask() {
            @Override
            public Mono<LoadWorldTaskResult> onEnterWorld() {
                return flush().then(Mono.just(
                        new DefaultLoadWorldTaskResult("大世界实体加载完成", LoadWorldTaskResultType.SUCCESS)));
            }
        });
    }

    /**
     * 或许就应该完全使用组件生命周期
     * start 建立订阅
     * enable 执行同步
     * disable 停止同步，清空所有实体额外放一个 api出来
     * destroy 销毁订阅
     *
     * enable 的时候启动同步
     *
     * 当外界因素变化的时候由外部触发同步.
     * 比如，监听玩家移动信息，移动执行距离后执行同步
     */
    @Override
    public void onEnable() {
        // 采取上下文脏的方式，而不是轮询
        // 注册定时消息, 每两秒同步一次，如果有外部的大改变，需要由外部flush
//        ConnectionHolder connectionHolder = getEntity().getComponent(ConnectionHolder.class);
//        EventLoop eventLoop = connectionHolder.getChannelHandlerContext().channel().eventLoop();
//        spawnSyncFeature = eventLoop.scheduleAtFixedRate(() -> {
//            try {
//                handleSpawnAndDespawn().subscribe();
//            } catch (Exception e) {
//                log.error(e.getMessage());
//            }
//        }, 0, 2000, TimeUnit.MILLISECONDS);
    }

    /**
     * 含有对端状态的组件，同时需要清理外部状态.
     * 含有异步行为，不要使用生命周期来控制行为
     *
     * disable 时候停止同步
     */
    @Override
    public void onDisable() {

        // 1. 取消定时任务
//        if (spawnSyncFeature != null) {
//            try {
//                spawnSyncFeature.cancel(true); // 立即取消并中断
//            } catch (Exception e) {
//                log.warn("Error cancelling spawn task", e);
//            }
//            spawnSyncFeature = null;
//        }
    }




    @Override
    public Mono<Void> flush() {
        return handleSpawnAndDespawn();
    }

    /**
     * 停止spawn，销毁所有实体
     */
    @Override
    public Mono<Void> destroyAllEntities() {

        return Mono.just(entityMap.keySet())
                .flatMap(this::notifyClientDespawnEntity)
                .doOnSuccess(x->{
                    entityMap.clear();
                    entityRids.clear();
                })
                .then();
    }

    @Override
    public void addSpawnSource(SpawnSource source) {
        this.source.register(source);
    }

    @Override
    public void removeSpawnSource(SpawnSource source) {
        this.source.unregister(source);
    }

    /**
     * 这个流一直没有完成
     */
    private Mono<Void> handleSpawnAndDespawn(){
        Flux<SpawnTask> entityFlux = getSpawnEntities(concernPosition);

        // 没有 spawn 过的实体和 dirty 的实体需要重新 spawn
        Mono<Void> spawnMono = entityFlux
                .filter(spawnEntity -> entityRids.add(spawnEntity.getEntityRid()))
                .flatMap(spawnTask->{
                    /// 从预制体中构建 go
                    String entityId = spawnTask.getEntityId();

                    return Mono.defer(()->{
                        // 从已经处在是实体中获取go
                        if(existsGameEntity(entityId)){

                            GameEntity gameEntity = getGameEntity(entityId);

                            // 替换实体rid
                            entityRids.remove(gameEntity.getEntityRid());
                            entityRids.add(spawnTask.getEntityRid());
                            gameEntity.setEntityRid(spawnTask.getEntityRid());

                            GameObject gameObject = gameEntity.getGameObject();
                            return Mono.just(gameObject);
                        }
                        else {
                            return prefabRepo.existsById(spawnTask.getPrefabPath())
                                    // 从预制体中获取go
                                    .flatMap(b->{
                                        if(b){
                                            return prefabRepo.findById(spawnTask.getPrefabPath())
                                                    .flatMap(prefab -> prefabInstantiation.instantiate(prefab, world));
                                        }
                                        // 空白go
                                        else {
                                            return Mono.just(world.createGameObject());
                                        }


                                    }).doOnSuccess(gameObject -> {
                                        // 应用实体初始位置信息
                                        gameObject.getTransform().setPosition(spawnTask.getPosition());
                                        gameObject.getTransform().setRotation(spawnTask.getRotation());

                                        // 准备实体的基础环境
                                        GameEntity gameEntity = new GameEntity(spawnTask.getEntityId(), spawnTask.getEntityRid(), spawnTask.getEntityType());
                                        gameObject.addComponent(gameEntity);

                                        ClientHolder clientHolder = new ClientHolder(client);
                                        gameObject.addComponent(clientHolder);
                                    });
                        }
                    }).flatMap(gameObject -> {
                        EntityContextImpl entityContext = new EntityContextImpl(spawnTask.getEntityId(), spawnTask.getEntityRid(), spawnTask.getEntityType(), getEntity(), world, gameObject);
                        // 重新初始化 entity.
                        return entityFactory.initializeEntity(entityContext)
                                .then(Mono.defer(()->{
                                    // 添加到服务器实体池
                                    addGameEntity(gameObject.getComponent(GameEntity.class));


                                    if(!gameObject.started()){
                                        gameObject.start();
                                    }
                                    // 通知客户端 spawn 实体
                                    return notifyClientSpawnEntities(spawnTask);
                                }));
                    });

                }).then();

        // 消失的entityId 需要 despawn
        Mono<Void> despawnMono = entityFlux.map(SpawnTask::getEntityId)
                .collectList()
                // 获取没出现的 entityId
                .map(entityIds->ListUtils.subtract(entityMap.keySet().stream().toList(), entityIds))
                .doOnNext(entityIds -> {
                    // 移除关于 entity 的信息
                    for (String entityId : entityIds) {
                        GameEntity gameEntity = entityMap.remove(entityId);
                        entityRids.remove(gameEntity.getEntityRid());
                    }
                })
                .flatMap(this::notifyClientDespawnEntity).then();

        return  Flux.concat(despawnMono, spawnMono).then();
    }

    private Mono<Void> notifyClientSpawnEntities(SpawnTask entity) {
        // TODO 聚合成单一消息
        var data = new SpawnEventDto();
        data.setEntityId(entity.getEntityId());
        data.setTag(entity.getEntityType());
        data.setPrefab(entity.getPrefabPath());
        data.setInitEnable(true);
        data.setPosition(entity.getPosition());
        data.setRotation(entity.getRotation());
        data.setEntityRid(entity.getEntityRid());

        return eventFacade.request(Mono.just(new SpawnEvent(data))).then();

    }
    private Mono<Void> notifyClientDespawnEntity(Collection<String> entityIds){
        // TODO 合并depsawn 消息
        return Flux.fromIterable(entityIds)
                .flatMap(entityId->{
                    var event = DespawnEvent.create(entityId);
                    return eventFacade.request(Mono.just(event));
                }).then();
    }

    /**
     * Generate flux of spawn tasks for world sync.
     * 查询数据库获取初始化世界的生成任务.
     * 初始化世界有两个过程
     * 1. 初始化玩家初始时，附近的生成任务
     * 2. 随着玩家移动，装载或者卸载生成物体.
     * 要保证这个卸载范围比物体的生效范围大得多才行.比如说 怪的重置范围外
     */
    private Flux<SpawnTask> getSpawnEntities(Vector3 concernPosition) {
        // 从数据数据源中查询
        return source.query(new SpawnContextImpl(concernPosition, client));
    }




    @Override
    public void addGameEntity(GameEntity entity) {
        entityMap.put(entity.getEntityId(), entity);
    }

    @Override
    public boolean existsGameEntity(String entityId) {
        return entityMap.containsKey(entityId);
    }

    @Override
    public GameEntity getGameEntity(String entryId) {
        return entityMap.get(entryId);
    }

    @Override
    public GameObject getGameObject(String entityId) {
        return entityMap.get(entityId).getGameObject();
    }
}
