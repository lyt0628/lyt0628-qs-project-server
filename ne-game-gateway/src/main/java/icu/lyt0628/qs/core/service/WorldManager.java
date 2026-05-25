package icu.lyt0628.qs.core.service;

import top.kzre.neframework.engine.GameWorld;

/**
 * 管理多个大世界，一个服务器可以维护多个大世界.
 */
public interface WorldManager {
    /**
     * 创建一个大世界
     */
    GameWorld createWorld();

    /**
     * 根据大世界id获取大世界
     */
    GameWorld getWorld(String worldId);

    /**
     * 销毁大世界
     */
    void destroyWorld(String worldId);

    void destroyWorld(GameWorld world);

    long getTimeStep();
}
