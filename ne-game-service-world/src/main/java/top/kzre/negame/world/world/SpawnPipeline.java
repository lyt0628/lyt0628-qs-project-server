package top.kzre.negame.world.world;

import lombok.extern.slf4j.Slf4j;
import top.kzre.negame.world.spawn.FilteredEntitySpawnSource;
import top.kzre.negame.world.spawn.LayeredSpawnSource;
import top.kzre.negame.world.spawn.PlayerSpawnSource;
import top.kzre.negame.world.spawn.SpawnSource;

/**
 * 生成管道：统一管理玩家生成源、基础生成源以及死亡过滤。
 * 对外提供添加待生成玩家、实体死亡通知、获取顶层源等操作。
 */
@Slf4j
public class SpawnPipeline {

    private final PlayerSpawnSource playerSpawnSource;
    private final FilteredEntitySpawnSource filteredSource;
    private final LayeredSpawnSource innerLayer;

    /**
     * @param playerSpawnSource 玩家生成源（由外部创建并传入）
     * @param baseSpawnSources  基础生成源（怪物、剧情等）
     */
    public SpawnPipeline(PlayerSpawnSource playerSpawnSource,
                         SpawnSource... baseSpawnSources) {
        this.playerSpawnSource = playerSpawnSource;
        this.innerLayer = new LayeredSpawnSource();
        innerLayer.register(playerSpawnSource);
        for (SpawnSource src : baseSpawnSources) {
            innerLayer.register(src);
        }
        this.filteredSource = new FilteredEntitySpawnSource();
        filteredSource.addSpawnSource(innerLayer);
    }

    /**
     * 添加待生成玩家
     */
    public void addPendingPlayer(String playerId) {
        log.info("SpawnPipeline.addPendingPlayer: playerId={}", playerId);

        playerSpawnSource.addPendingPlayer(playerId);
    }

    /**
     * 通知实体死亡
     */
    public void onEntityDeath(String entityId) {
        log.info("SpawnPipeline.onEntityDeath: entityId={}", entityId);

        filteredSource.addDeadEntityId(entityId);
    }

    /**
     * 获取顶层生成源（供 EntitySpawnManager 使用）
     */
    public SpawnSource getTopSource() {
        return filteredSource;
    }

    /**
     * 重置所有生成源及死亡列表
     */
    public void reset() {
        filteredSource.reset();
    }

    /**
     * 动态添加基础生成源
     */
    public void addBaseSource(SpawnSource source) {
        innerLayer.register(source);
    }
}