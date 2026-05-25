package top.kzre.negame.world.world.player;

/**
 * 管理世界内所有玩家的连接、实体ID及位置查询。
 */
public interface PlayerManager extends
        PlayerConnectionManager,
        PlayerEntityManager,
        PlayerAoiCacheManager,
        PlayerRttManager,
        PlayerPositionHistoryManager {
}