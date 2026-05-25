package top.kzre.negame.world.world.player;

import icu.lyt0628.physics.api.math.Vector3;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import top.kzre.negame.world.entity.EntityManager;
import top.kzre.negame.world.model.LocationSnapshot;
import top.kzre.negame.world.model.PlayerRttInfo;
import top.kzre.negame.worldgrpc.proto.WorldEvent;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

@Slf4j
public final class PlayerManagerImpl implements PlayerManager {

    // 历史位置保留数量限制
    private static final int MAX_HISTORY_SIZE = 300;
    // 统一的玩家上下文
    private final Map<String, PlayerContext> players = new ConcurrentHashMap<>();

    @Override
    public void register(String playerId, StreamObserver<WorldEvent> observer, String entityId) {
        if (players.containsKey(playerId)) {
            log.warn("Player already registered, ignoring duplicate. playerId={}", playerId);
            return;
        }
        log.info("PlayerManager.register: playerId={}, entityId={}, current players before: {}",
                playerId, entityId, players.size());
        PlayerContext ctx = new PlayerContext();
        ctx.observer = observer;
        ctx.entityId = entityId;
        players.put(playerId, ctx);
        log.info("PlayerManager.register: done. Total players now: {}", players.size());
    }

    @Override
    public void unregister(String playerId) {
        log.info("PlayerManager.unregister: playerId={}, current players before: {}",
                playerId, players.size());
        players.remove(playerId);
        log.info("PlayerManager.unregister: done. Total players now: {}", players.size());
    }

    @Override
    public void updateEntityId(String playerId, String newEntityId) {
        PlayerContext ctx = players.get(playerId);
        if (ctx != null) {
            log.info("PlayerManager.updateEntityId: playerId={}, newEntityId={}", playerId, newEntityId);
            ctx.entityId = newEntityId;
        } else {
            log.warn("PlayerManager.updateEntityId: playerId={} not found", playerId);
        }
    }

    @Override
    public Optional<StreamObserver<WorldEvent>> getObserver(String playerId) {
        PlayerContext ctx = players.get(playerId);
        return Optional.ofNullable(ctx != null ? ctx.observer : null);
    }

    @Override
    public Set<String> getOnlinePlayerIds() {
        return new HashSet<>(players.keySet());
    }

    @Override
    public Map<String, Vector3> getPlayerPositions(EntityManager entityManager) {
        Map<String, Vector3> positions = new HashMap<>();
        for (Map.Entry<String, PlayerContext> entry : players.entrySet()) {
            String playerId = entry.getKey();
            String entityId = entry.getValue().entityId;
            if (entityId != null) {
                entityManager.findByEntityId(entityId).ifPresent(go ->
                        positions.put(playerId, go.getTransform().getPosition())
                );
            }
        }
        return positions;
    }

    @Override
    public Optional<String> getPlayerEntityId(String playerId) {
        PlayerContext ctx = players.get(playerId);
        return Optional.ofNullable(ctx != null ? ctx.entityId : null);
    }

    @Override
    public boolean isEmpty() {
        return players.isEmpty();
    }

    @Override
    public Map<String, Vector3> getOrCreateKnownPositions(String playerId) {
        PlayerContext ctx = players.get(playerId);
        if (ctx == null) {
            return Collections.emptyMap();
        }
        return ctx.knownPositions;
    }

    @Override
    public void removeKnownPositions(String playerId) {
        PlayerContext ctx = players.get(playerId);
        if (ctx != null) {
            ctx.knownPositions.clear();
        }
    }

    /**
     * 更新玩家 RTT 信息（根据客户端上报的 RttMetrics）。
     */
    @Override
    public void updatePlayerRtt(String playerId, PlayerRttInfo newInfo) {
        PlayerContext ctx = players.get(playerId);
        if (ctx == null) {
            log.warn("updatePlayerRtt: playerId={} not found", playerId);
            return;
        }
        PlayerRttInfo info = ctx.rttInfo;
        info.setSmoothedRttMs(newInfo.getSmoothedRttMs());
        info.setRttVarianceMs(newInfo.getRttVarianceMs());
        info.setMinRttMs(newInfo.getMinRttMs());
        info.setMaxRttMs(newInfo.getMaxRttMs());
        info.setAverageRttMs(newInfo.getAverageRttMs());
        info.setLossRate(newInfo.getLossRate());
        info.setTimeoutCount(newInfo.getTimeoutCount());
        info.setUpdateCount(newInfo.getUpdateCount());
        info.setLastUpdateTimestamp(System.currentTimeMillis());
        log.debug("RTT updated for player {}: smoothed={}ms, lossRate={}", playerId, info.getSmoothedRttMs(), info.getLossRate());
    }

    // ---------- 新增 RTT 与历史位置管理方法 ----------

    /**
     * 获取玩家的 RTT 信息。
     */
    @Override
    public Optional<PlayerRttInfo> getPlayerRttInfo(String playerId) {
        PlayerContext ctx = players.get(playerId);
        return Optional.ofNullable(ctx != null ? ctx.rttInfo : null);
    }

    /**
     * 记录玩家的历史位置快照（服务器主循环或移动校验时调用）。
     */
    @Override
    public void recordPlayerPosition(String playerId, long timestamp, Vector3 position) {
        PlayerContext ctx = players.get(playerId);
        if (ctx == null) {
            log.warn("recordPlayerPosition: playerId={} not found", playerId);
            return;
        }
        Deque<LocationSnapshot> deque = ctx.historyPositions;
        deque.addLast(new LocationSnapshot(timestamp, position));
        while (deque.size() > MAX_HISTORY_SIZE) {
            deque.pollFirst();
        }
    }

    /**
     * 根据时间戳查找最接近的历史位置，用于回溯校验。
     *
     * @param playerId        玩家ID
     * @param targetTimestamp 目标时间戳（毫秒）
     * @return 最接近的历史位置，若无历史记录返回 Optional.empty()
     */
    @Override
    public Optional<Vector3> getPlayerPositionAt(String playerId, long targetTimestamp) {
        PlayerContext ctx = players.get(playerId);
        if (ctx == null) return Optional.empty();

        Deque<LocationSnapshot> deque = ctx.historyPositions;
        if (deque.isEmpty()) return Optional.empty();

        LocationSnapshot closest = null;
        long minDiff = Long.MAX_VALUE;
        for (LocationSnapshot snap : deque) {
            long diff = Math.abs(snap.timestamp() - targetTimestamp);
            if (diff < minDiff) {
                minDiff = diff;
                closest = snap;
            } else {
                // 由于时间单调递增，差异开始变大时可停止搜索
                break;
            }
        }
        return Optional.ofNullable(closest != null ? closest.position() : null);
    }

    /**
     * 清理某个玩家的历史位置（主动释放内存）。
     */
    @Override
    public void clearPlayerHistory(String playerId) {
        PlayerContext ctx = players.get(playerId);
        if (ctx != null) {
            ctx.historyPositions.clear();
        }
    }

    /**
     * 玩家上下文，聚合所有与该玩家相关的数据。
     */
    private static class PlayerContext {
        final Map<String, Vector3> knownPositions = new ConcurrentHashMap<>();
        final PlayerRttInfo rttInfo = new PlayerRttInfo();
        final Deque<LocationSnapshot> historyPositions = new ConcurrentLinkedDeque<>();
        volatile StreamObserver<WorldEvent> observer;
        volatile String entityId;
    }
}