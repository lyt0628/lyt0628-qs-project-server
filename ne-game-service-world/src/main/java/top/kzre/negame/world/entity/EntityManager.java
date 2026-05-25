package top.kzre.negame.world.entity;

import top.kzre.neframework.engine.GameObject;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface EntityManager {
    void register(Entity entity);

    void unregister(Entity entity);

    GameObject unregister(String entityId);

    Optional<GameObject> findByEntityId(String entityId);

    List<GameObject> findByEntityRid(String entityRid);

    List<GameObject> findByEntityType(String entityType);

    boolean existsByEntityId(String entityId);

    /**
     * 获取当前所有业务实体  /** 新增：获取世界中所有 GameObject 的快照（用于 AOI 遍历）
     */
    List<GameObject> getAllGameObjects();

    Set<String> allEntityIds();
}