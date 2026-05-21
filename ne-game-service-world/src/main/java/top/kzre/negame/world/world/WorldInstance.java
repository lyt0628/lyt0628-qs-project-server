package top.kzre.negame.world.world;

import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import org.luaj.vm2.Globals;
import org.luaj.vm2.lib.jse.JsePlatform;
import top.kzre.neframework.engine.GameWorld;
import top.kzre.negame.world.entity.EntityManager;
import top.kzre.negame.world.entity.EntityManagerImpl;
import top.kzre.negame.world.entity.WorldAttributes;
import top.kzre.negame.worldgrpc.proto.WorldEvent;

import java.util.concurrent.*;

@Slf4j
public class WorldInstance {
    private final GameWorld gameWorld;
    private final ScheduledExecutorService executor;

    private ScheduledFuture<?> updateFuture;
    private final long timeStepMs;

    // 玩家流式连接：playerId -> StreamObserver<WorldEvent>
    private final ConcurrentHashMap<String, StreamObserver<WorldEvent>> players = new ConcurrentHashMap<>();

    public WorldInstance(GameWorld gameWorld, long timeStepMs) {
        this.gameWorld = gameWorld;
        this.timeStepMs = timeStepMs;

        // 挂载到引擎层
        gameWorld.attr(WorldAttributes.ENTITY_MANAGER_KEY).set(new EntityManagerImpl());
        gameWorld.attr(WorldAttributes.LUA_GLOBAL).set(JsePlatform.standardGlobals());
        this.executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "world-" + gameWorld.getWorldId());
            t.setDaemon(true);
            return t;
        });
    }

    public void startUpdateLoop() {
        updateFuture = executor.scheduleAtFixedRate(() -> {
            try {
                gameWorld.update(timeStepMs);
                // 更新后推送事件给所有玩家
                pushWorldEvents();
            } catch (Exception e) {
                log.error("World update error", e);
            }
        }, 0, timeStepMs, TimeUnit.MILLISECONDS);
    }

    public void addPlayer(String playerId, StreamObserver<WorldEvent> responseObserver) {
        // 创建玩家实体，设置战斗属性快照等
        // ...
        players.put(playerId, responseObserver);
    }

    public void removePlayer(String playerId) {
        players.remove(playerId);
        // 移除玩家实体
    }

    private void pushWorldEvents() {
        // 遍历实体变化，生成 WorldEvent 推送给所有玩家
        // 简单示例：发送所有实体位置更新
        for (var entry : players.entrySet()) {
            StreamObserver<WorldEvent> observer = entry.getValue();
            // 构造 EntityUpdate 等事件
            // observer.onNext(event);
        }
    }

    public void destroy() {
        if (updateFuture != null) updateFuture.cancel(false);
        executor.shutdownNow();
        gameWorld.destroyAllGameObjects();
    }

    public GameWorld getGameWorld() { return gameWorld; }


}