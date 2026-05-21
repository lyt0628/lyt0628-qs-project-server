package top.kzre.negame.world.entity;

import top.kzre.neframework.engine.GameObject;
import java.util.List;
import java.util.Optional;

public interface EntityManager {
    /**
     * 注册一个业务实体，使其可被管理。
     * 通常在 Entity 组件的 start() 中调用。
     */
    void register(Entity entity);

    /**
     * 注销一个业务实体。
     * 通常在 Entity 组件的 onDestroy() 中调用。
     */
    void unregister(Entity entity);

    // --- 核心查询方法 ---

    /** 根据业务实体ID (entityId) 查找唯一的 GameObject */
    Optional<GameObject> findByEntityId(String entityId);

    /** 根据业务配置ID (entityRid) 查找所有 GameObject (如同一类怪物的所有实例) */
    List<GameObject> findByEntityRid(String entityRid);

    /** 根据实体类型 (entityType) 查找所有 GameObject */
    List<GameObject> findByEntityType(String entityType);

    /** 判断指定业务ID的实体是否存在 */
    boolean existsByEntityId(String entityId);
}