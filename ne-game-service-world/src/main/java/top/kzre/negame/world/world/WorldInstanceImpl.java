package top.kzre.negame.world.world;

import icu.lyt0628.physics.api.math.Vector3;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import org.luaj.vm2.lib.jse.JsePlatform;
import reactor.core.scheduler.Scheduler;
import top.kzre.neframework.engine.GameObject;
import top.kzre.neframework.engine.GameWorld;
import top.kzre.neframework.simplemessager.DefaultMessager;
import top.kzre.negame.world.builder.EntityBuilder;
import top.kzre.negame.world.ecs.ComponentTypeRegistry;
import top.kzre.negame.world.ecs.WorldSystemManager;
import top.kzre.negame.world.ecs.WorldSystemManagerImpl;
import top.kzre.negame.world.entity.EntityManager;
import top.kzre.negame.world.entity.EntityManagerImpl;
import top.kzre.negame.world.entity.WorldAttributes;
import top.kzre.negame.world.spawn.EntitySpawnManager;
import top.kzre.negame.world.spawn.EntitySpawnManagerImpl;
import top.kzre.negame.world.spawn.PlayerSpawnSource;
import top.kzre.negame.world.spawn.SpawnSource;
import top.kzre.negame.world.world.aoi.AoiStrategy;
import top.kzre.negame.world.world.aoi.DebugFullAoi;
import top.kzre.negame.world.world.aoi.SimpleRadiusAoi;
import top.kzre.negame.world.world.player.PlayerManager;
import top.kzre.negame.world.world.player.PlayerManagerImpl;
import top.kzre.negame.worldgrpc.proto.WorldEvent;
import top.kzre.negame.worldgrpc.proto.WorldInitialSpawnComplete;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.*;

@Slf4j
public class WorldInstanceImpl implements WorldInstance {

    private final GameWorld gameWorld;
    private final long timeStepMs;
    private final EntitySpawnManager entitySpawnManager;
    private final SpawnPipeline spawnPipeline;          // 替代原来的多个生成源字段
    private final WorldThreadScheduler worldScheduler;
    private final ScheduledExecutorService executor;
    private final PlayerManager playerManager;
    private final AoiStrategy aoiStrategy;
    private final WorldSystemManagerImpl systemManager;
    private final long aoiIntervalMs;
    private ScheduledFuture<?> updateFuture;
    // AOI 频率控制
    private long lastAoiTime = 0;

    public WorldInstanceImpl(GameWorld gameWorld,
                             long timeStepMs,
                             EntityBuilder builderDispatcher,
                             String ownerId,
                             PlayerSpawnSource playerSpawnSource,
                             boolean aoiEnabled,
                             float aoiRadius,
                             ComponentTypeRegistry componentTypeRegistry, long aoiIntervalMs,
                             SpawnSource... baseSpawnSources) {
        this.gameWorld = gameWorld;
        this.timeStepMs = timeStepMs;
        this.aoiIntervalMs = aoiIntervalMs;
        this.playerManager = new PlayerManagerImpl();

        // 挂载 WorldMeta
        WorldMeta meta = new WorldMeta(gameWorld.getWorldId(), ownerId);
        gameWorld.attr(WorldAttributes.WORLD_META_KEY).set(meta);

        // 挂载 EntityManager
        EntityManagerImpl entityManager = new EntityManagerImpl(componentTypeRegistry);
        gameWorld.attr(WorldAttributes.ENTITY_MANAGER_KEY).set(entityManager);
        gameWorld.attr(WorldAttributes.ECS_COMPONENT_MANAGER_KEY).set(entityManager);
        systemManager = new WorldSystemManagerImpl(gameWorld, entityManager);

        // 挂载 WorldThreadScheduler
        Queue<Runnable> pendingTasks = new ConcurrentLinkedQueue<>();
        this.worldScheduler = new WorldThreadScheduler(pendingTasks);
        gameWorld.attr(WorldAttributes.WORLD_SCHEDULER_KEY).set(worldScheduler);

        // 挂载消息总线
        gameWorld.attr(WorldAttributes.MESSAGER).set(new DefaultMessager());
        gameWorld.attr(WorldAttributes.LUA_GLOBAL).set(JsePlatform.standardGlobals());
        gameWorld.attr(WorldAttributes.WORLD_INSTANCE).set(this);
        // 创建生成管道（统一管理所有生成源）
        this.spawnPipeline = new SpawnPipeline(playerSpawnSource, baseSpawnSources);
        // 用管道的顶层源创建生成管理器
        this.entitySpawnManager = new EntitySpawnManagerImpl(gameWorld, builderDispatcher, spawnPipeline.getTopSource());

        // AOI 策略
        this.aoiStrategy = aoiEnabled ? new SimpleRadiusAoi(aoiRadius) : new DebugFullAoi();

        // 执行器
        this.executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "world-" + gameWorld.getWorldId());
            t.setDaemon(true);
            return t;
        });

        // 构造函数末尾
        log.info("WorldInstance created: worldId={}, aoiEnabled={}, aoiRadius={}",
                gameWorld.getWorldId(), aoiEnabled, aoiRadius);
    }

    // ==================== 生命周期 ====================
    @Override
    public void startUpdateLoop() {
        if (updateFuture != null) return;
        log.info("WorldInstance.startUpdateLoop: worldId={}", gameWorld.getWorldId());


        updateFuture = executor.scheduleAtFixedRate(() -> {
            if (worldScheduler.getWorldThread() == null) {
                worldScheduler.setWorldThread(Thread.currentThread());
            }
            try {
                gameWorld.update(timeStepMs);
                systemManager.updateSystems(timeStepMs);

                EntityManager em = getEntityManager();
                Map<String, Vector3> positions = playerManager.getPlayerPositions(em);
                entitySpawnManager.flush(new ArrayList<>(positions.values()));
                worldScheduler.drain();
                pushWorldEvents(false);
            } catch (Exception e) {
                log.error("World update error", e);
            }
        }, 0, timeStepMs, TimeUnit.MILLISECONDS);
    }

    @Override
    public void destroy() {
        if (updateFuture != null) {
            updateFuture.cancel(false);
            updateFuture = null;
        }
        executor.shutdownNow();
        gameWorld.destroyAllGameObjects();
    }

    // ==================== 玩家管理 ====================
    @Override
    public boolean isOwner(String playerId) {
        return gameWorld.attr(WorldAttributes.WORLD_META_KEY)
                .get()
                .map(meta -> meta.getOwnerId().equals(playerId))
                .orElse(false);
    }

    @Override
    public void addPlayer(String playerId, StreamObserver<WorldEvent> observer) {
        log.info("WorldInstance.addPlayer: playerId={}", playerId);

        playerManager.register(playerId, observer, playerId);
    }

    @Override
    public void removePlayer(String playerId) {
        playerManager.unregister(playerId);
    }

    /**
     * 委托给生成管道
     */
    @Override
    public void addPendingPlayer(String playerId) {
        log.info("WorldInstance.addPendingPlayer: playerId={}", playerId);

        spawnPipeline.addPendingPlayer(playerId);
    }

    @Override
    public void performInitialSpawn(String playerId) {

        EntityManager em = getEntityManager();
        log.info("pushWorldEvents called, player count: {}, entity count: {}",
                playerManager.getOnlinePlayerIds().size(),
                em.getAllGameObjects().size());

        Map<String, Vector3> positions = playerManager.getPlayerPositions(em);
        List<Vector3> posList = new ArrayList<>(positions.values());

        log.info("performInitialSpawn: positions count={}", posList.size());
        entitySpawnManager.flushAsync(posList)
                .publishOn(worldScheduler)
                .subscribe(
                        v -> {
                        }, // Mono<Void> 不会触发 onNext，这里留空
                        error -> log.error("Initial spawn failed for player {}", playerId, error),
                        () -> {
                            log.info("!!! performInitialSpawn onComplete START for playerId={}", playerId);
                            // 立即打印当前实体数量
                            List<GameObject> all = em.getAllGameObjects();
                            log.info("!!! Before pushWorldEvents - entity count: {}", all.size());
                            // 手动广播一次
                            pushWorldEvents(true);
                            log.info("!!! After pushWorldEvents");

                            // 更新玩家当前操作实体
                            playerManager.updateEntityId(playerId, playerId);


                            playerManager.getObserver(playerId).ifPresent(obs -> {
                                obs.onNext(WorldEvent.newBuilder()
                                        .setInitialSpawnComplete(WorldInitialSpawnComplete.getDefaultInstance())
                                        .build());
                                log.info("!!! Sent WorldInitialSpawnComplete to playerId={}", playerId);
                            });
                        }
                );
    }

    // ==================== 死亡通知 ====================

    /**
     * 委托给生成管道
     */
    @Override
    public void onEntityDeath(String entityId) {
        spawnPipeline.onEntityDeath(entityId);
    }

    @Override
    public GameWorld getGameWorld() {
        return gameWorld;
    }

    @Override
    public WorldSystemManager getSystemManager() {
        return systemManager;
    }

    @Override
    public Scheduler getScheduler() {
        return worldScheduler;
    }

    // ==================== 内部辅助 ====================
    @Override
    public EntityManager getEntityManager() {
        return gameWorld.attr(WorldAttributes.ENTITY_MANAGER_KEY)
                .get()
                .orElseThrow(() -> new IllegalStateException("EntityManager not set"));
    }

    private void pushWorldEvents(boolean force) {
        if (!force) {
            long now = gameWorld.getTimeMillis();
            if (now - lastAoiTime < aoiIntervalMs) {
                return;   // 未到间隔，跳过本次广播
            }
            lastAoiTime = now;
        }

        EntityManager em = getEntityManager();
        List<GameObject> allEntities = em.getAllGameObjects();
        aoiStrategy.broadcast(playerManager, allEntities, em);
    }

    @Override
    public PlayerManager getPlayerManager() {
        return playerManager;
    }
}