package icu.lyt0628.qs.client.spawn;

import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.GameEntity;

/**
 * 服务器的 Entity 也需要统一管理
 */
public interface GameEntityManager {
    void addGameEntity(GameEntity entry);
    boolean existsGameEntity(String entityId);
    /**
     * 明显的非异步，无异常，无计算的接口就不要用响应式方式暴露，
     * 减小复杂度
     */
    GameEntity getGameEntity(String entryId);
    GameObject getGameObject(String entityId);
}
