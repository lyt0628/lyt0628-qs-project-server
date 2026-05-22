package top.kzre.negame.world.spawn;


import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import top.kzre.negame.world.domain.model.EntityType;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

@Slf4j
public class PlayerSpawnSource implements SpawnSource {

    private final Queue<PlayerSpawnRequest> pending = new ConcurrentLinkedQueue<>();
    private volatile boolean dirty;

    // 硬编码默认出生点
    private static final Vector3 DEFAULT_SPAWN_POS = new Vector3(0, 10, 0);
    private static final Quaternion DEFAULT_SPAWN_ROT = new Quaternion(0, 0, 0, 1);
    private static final String DEFAULT_PREFAB = "player_default";

    /**
     * 添加待生成玩家（使用默认出生点）
     */

    public void addPendingPlayer(String playerId) {
        addPendingPlayer(playerId, DEFAULT_PREFAB, DEFAULT_SPAWN_POS, DEFAULT_SPAWN_ROT);
    }

    /**
     * 添加待生成玩家（自定义出生点）
     */
    public void addPendingPlayer(String playerId, String prefabPath, Vector3 position, Quaternion rotation) {
        log.info("PlayerSpawnSource.addPendingPlayer: playerId={}", playerId);
        pending.add(new PlayerSpawnRequest(playerId, prefabPath, position, rotation));
        dirty = true;
    }

    @Override
    public Mono<SpawnResult> query(SpawnContext context) {
        log.info("PlayerSpawnSource.query: pending players count={}", pending.size());
        if (pending.isEmpty()) {
            return Mono.just(new SpawnResultImpl(List.of(), List.of()));
        }

        List<SpawnTask> tasks = new ArrayList<>();
        PlayerSpawnRequest req;
        while ((req = pending.poll()) != null) {
            tasks.add(new DefaultSpawnTask(
                    req.playerId,
                    req.playerId,      // entityRid 就是 playerId
                    EntityType.PLAYER,
                    req.prefabPath,
                    req.position,
                    req.rotation
            ));
        }
        dirty = false;

        log.info("PlayerSpawnSource.query: returning tasks count={}", tasks.size());
        return Mono.just(new SpawnResultImpl(tasks, List.of()));
    }

    @Override
    public boolean isDirty(SpawnContext context) {
        return dirty;
    }

    @Override
    public void reset() {
        pending.clear();
        dirty = false;
    }

    // 内部数据类
    private static class PlayerSpawnRequest {
        final String playerId;
        final String prefabPath;
        final Vector3 position;
        final Quaternion rotation;

        PlayerSpawnRequest(String playerId, String prefabPath, Vector3 position, Quaternion rotation) {
            this.playerId = playerId;
            this.prefabPath = prefabPath;
            this.position = position;
            this.rotation = rotation;
        }
    }
}