package top.kzre.negame.world.spawn;

import icu.lyt0628.qs.core.domain.GameEntity;
import top.kzre.neframework.engine.GameObject;

import java.util.Optional;

/**
 * 服务器的 Entity 也需要统一管理
 */
public interface EntityManager {

    boolean existsEntity(String entityId);

    /**
     * 明显的非异步，无异常，无计算的接口就不要用响应式方式暴露，
     * 减小复杂度
     */
    @Deprecated
    GameEntity getGameEntity(String entryId);

    @Deprecated
    GameObject getEntityx(String entityId);

    Optional<GameObject> getEntity(String entity);
}
