package top.kzre.negame.world.world;


public interface WorldManager {
    /**
     * 创建一个新的游戏世界
     *
     * @param ownerId 创建世界的玩家 ID（或其他标识）
     * @return 新世界的唯一 ID
     */
    String createWorld(String ownerId);

    /**
     * 根据世界 ID 获取世界实例
     *
     * @param worldId 世界 ID
     * @return WorldInstance 实例，如果不存在则返回 null
     */
    WorldInstance getWorld(String worldId);

    /**
     * 销毁指定世界（停止更新、清理实体）
     *
     * @param worldId 世界 ID
     */
    void destroyWorld(String worldId);
}
