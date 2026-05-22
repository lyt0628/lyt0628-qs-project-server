package top.kzre.negame.world.world;

import icu.lyt0628.physics.api.math.Vector3;
import io.grpc.stub.StreamObserver;
import top.kzre.neframework.engine.GameWorld;
import top.kzre.negame.world.ecs.WorldSystemManager;
import top.kzre.negame.world.entity.EntityManager;
import top.kzre.negame.worldgrpc.proto.WorldEvent;

public interface WorldInstance {
    void startUpdateLoop();
    void destroy();

    // 玩家管理
    boolean isOwner(String playerId);
    void addPlayer(String playerId, StreamObserver<WorldEvent> observer);
    void removePlayer(String playerId);
    void addPendingPlayer(String playerId);
    void performInitialSpawn(String playerId);

    // 死亡通知
    void onEntityDeath(String entityId);

    // 获取游戏世界引擎
    GameWorld getGameWorld();

    // 获取系统管理器（用于注册ECS系统）
    WorldSystemManager getSystemManager();

    // ==================== 内部辅助 ====================
    EntityManager getEntityManager();

    PlayerManager getPlayerManager();
}