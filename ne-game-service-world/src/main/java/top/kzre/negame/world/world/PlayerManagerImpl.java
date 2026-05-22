package top.kzre.negame.world.world;

import icu.lyt0628.physics.api.math.Vector3;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import top.kzre.negame.world.entity.EntityManager;
import top.kzre.negame.worldgrpc.proto.WorldEvent;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public final class PlayerManagerImpl implements PlayerManager{

    // 使用 ConcurrentHashMap 保证并发安全
    private final Map<String, StreamObserver<WorldEvent>> playerObservers = new ConcurrentHashMap<>();
    private final Map<String, String> playerEntityIdMap = new ConcurrentHashMap<>();
    // 每个玩家的私有位置缓存，用于 AOI
    private final Map<String, Map<String, Vector3>> playerKnownPositions = new ConcurrentHashMap<>();

    /**
     * 注册玩家（进入世界时调用）。
     * 如果玩家已存在，则不会重复注册，仅记录警告。
     * @param playerId 玩家业务ID
     * @param observer gRPC 流
     * @param entityId 玩家对应的实体业务ID（初始生成后确定，可后续更新）
     */
    @Override
    public void register(String playerId, StreamObserver<WorldEvent> observer, String entityId) {
        // 防止重复注册
        if (playerObservers.containsKey(playerId)) {
            log.warn("Player already registered, ignoring duplicate. playerId={}", playerId);
            return;
        }
        log.info("PlayerManager.register: playerId={}, entityId={}, current players count before: {}",
                playerId, entityId, playerObservers.size());
        playerObservers.put(playerId, observer);
        playerEntityIdMap.put(playerId, entityId);
        log.info("PlayerManager.register: done. Total players now: {}", playerObservers.size());
    }

    /** 移除玩家（离开世界或断开连接） */
    @Override
    public void unregister(String playerId) {
        log.info("PlayerManager.unregister: playerId={}, current players before: {}",
                playerId, playerObservers.size());
        playerObservers.remove(playerId);
        playerEntityIdMap.remove(playerId);
        // 同时清理该玩家的已知位置缓存，避免内存泄漏
        playerKnownPositions.remove(playerId);
        log.info("PlayerManager.unregister: done. Total players now: {}", playerObservers.size());
    }

    /** 更新玩家的实体ID（例如切换角色后） */
    @Override
    public void updateEntityId(String playerId, String newEntityId) {
        if (playerObservers.containsKey(playerId)) {
            log.info("PlayerManager.updateEntityId: playerId={}, newEntityId={}", playerId, newEntityId);
            playerEntityIdMap.put(playerId, newEntityId);
        } else {
            log.warn("PlayerManager.updateEntityId: playerId={} not found in observers", playerId);
        }
    }

    /** 获取玩家 gRPC 流 */
    @Override
    public Optional<StreamObserver<WorldEvent>> getObserver(String playerId) {
        return Optional.ofNullable(playerObservers.get(playerId));
    }

    /** 获取当前所有在线玩家ID（返回不可变副本，避免外部修改） */
    @Override
    public Set<String> getOnlinePlayerIds() {
        return new HashSet<>(playerObservers.keySet());
    }

    /**
     * 获取所有在线玩家的当前位置映射 (playerId → position)。
     * 此方法是线程安全的，因为它只读取 ConcurrentHashMap，且 find 操作返回 Optional。
     */
    @Override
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
    @Override
    public Optional<String> getPlayerEntityId(String playerId) {
        return Optional.ofNullable(playerEntityIdMap.get(playerId));
    }

    /** 检查是否有在线玩家 */
    @Override
    public boolean isEmpty() {
        return playerObservers.isEmpty();
    }

    /**
     * 获取或创建某个玩家的私有已知位置缓存（用于 AOI）。
     * @param playerId 玩家ID
     * @return 该玩家的位置缓存 Map（线程安全）
     */
    @Override
    public Map<String, Vector3> getOrCreateKnownPositions(String playerId) {
        return playerKnownPositions.computeIfAbsent(playerId, k -> new ConcurrentHashMap<>());
    }

    /**
     * 移除某个玩家的已知位置缓存（玩家离线时调用）。
     */
    @Override
    public void removeKnownPositions(String playerId) {
        playerKnownPositions.remove(playerId);
    }
}