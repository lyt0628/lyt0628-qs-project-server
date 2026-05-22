package top.kzre.negame.world.world;

import icu.lyt0628.physics.api.math.Vector3;
import io.grpc.stub.StreamObserver;
import top.kzre.negame.world.entity.EntityManager;
import top.kzre.negame.worldgrpc.proto.WorldEvent;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;


/**
 * 管理世界内所有玩家的连接、实体ID及位置查询。
 * 内部维护 playerId → StreamObserver 和 playerId → entityId 的映射。
 */
public class PlayerManager {

    private final Map<String, StreamObserver<WorldEvent>> playerObservers = new ConcurrentHashMap<>();
    private final Map<String, String> playerEntityIdMap = new ConcurrentHashMap<>(); // playerId → entityId

    /**
     * 注册玩家（进入世界时调用）。
     * @param playerId 玩家业务ID
     * @param observer gRPC 流
     * @param entityId 玩家对应的实体业务ID（初始生成后确定，可后续更新）
     */
    public void register(String playerId, StreamObserver<WorldEvent> observer, String entityId) {
        playerObservers.put(playerId, observer);
        playerEntityIdMap.put(playerId, entityId);
    }

    /** 移除玩家（离开世界或断开连接） */
    public void unregister(String playerId) {
        playerObservers.remove(playerId);
        playerEntityIdMap.remove(playerId);
    }

    /** 更新玩家的实体ID（例如切换角色后） */
    public void updateEntityId(String playerId, String newEntityId) {
        if (playerObservers.containsKey(playerId)) {
            playerEntityIdMap.put(playerId, newEntityId);
        }
    }

    /** 获取玩家 gRPC 流 */
    public Optional<StreamObserver<WorldEvent>> getObserver(String playerId) {
        return Optional.ofNullable(playerObservers.get(playerId));
    }

    /** 获取当前所有在线玩家ID */
    public Set<String> getOnlinePlayerIds() {
        return new HashSet<>(playerObservers.keySet());
    }

    /**
     * 获取所有在线玩家的当前位置映射 (playerId → position)。
     * 注意：此方法会从 EntityManager 中查找实体，但实体ID已缓存在本管理器，避免了遍历所有实体。
     */
    public Map<String, Vector3> getPlayerPositions(EntityManager entityManager) {
        Map<String, Vector3> positions = new HashMap<>();
        for (Map.Entry<String, String> entry : playerEntityIdMap.entrySet()) {
            String playerId = entry.getKey();
            String entityId = entry.getValue();
            entityManager.findByEntityId(entityId).ifPresent(go ->
                    positions.put(playerId, go.getTransform().getPosition())
            );
        }
        return positions;
    }

    /** 根据玩家ID获取其当前实体ID（用于 AOI 广播中跳过自身） */
    public Optional<String> getPlayerEntityId(String playerId) {
        return Optional.ofNullable(playerEntityIdMap.get(playerId));
    }

    /** 检查是否有在线玩家 */
    public boolean isEmpty() {
        return playerObservers.isEmpty();
    }
}