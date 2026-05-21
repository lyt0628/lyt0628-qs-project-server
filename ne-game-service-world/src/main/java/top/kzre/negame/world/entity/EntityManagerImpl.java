package top.kzre.negame.world.entity;

import lombok.extern.slf4j.Slf4j;
import top.kzre.neframework.engine.GameObject;
import java.util.*;

@Slf4j
public class EntityManagerImpl implements EntityManager {

    // 核心索引：业务ID → 唯一的 GameObject
    private final Map<String, GameObject> entityIdMap = new HashMap<>();
    // 辅助索引：配置ID → GameObject 列表（支持多个实例）
    private final Map<String, List<GameObject>> entityRidMap = new HashMap<>();
    // 辅助索引：类型 → GameObject 列表
    private final Map<String, List<GameObject>> entityTypeMap = new HashMap<>();

    @Override
    public void register(Entity entity) {
        GameObject gameObject = entity.getGameObject();
        if (gameObject == null) {
            log.warn("Entity [{}] has null gameObject, skipping registration", entity.getEntityId());
            return;
        }

        String entityId = entity.getEntityId();
        if (entityId == null || entityId.isBlank()) {
            log.error("Entity with empty entityId cannot be registered, gameObject: {}", gameObject.getId());
            return;
        }

        // 检查是否已存在（避免意外覆盖）
        if (entityIdMap.containsKey(entityId)) {
            log.error("EntityId [{}] already registered! Existing gameObject: {}, new: {}",
                    entityId, entityIdMap.get(entityId).getId(), gameObject.getId());
            return;
        }

        String entityRid = entity.getEntityRid();
        String entityType = entity.getEntityType();

        // 维护主索引
        entityIdMap.put(entityId, gameObject);
        // 辅助索引：按需创建列表
        entityRidMap.computeIfAbsent(entityRid, k -> new ArrayList<>()).add(gameObject);
        entityTypeMap.computeIfAbsent(entityType, k -> new ArrayList<>()).add(gameObject);
    }

    @Override
    public void unregister(Entity entity) {
        String entityId = entity.getEntityId();
        if (entityId == null) return;

        GameObject gameObject = entity.getGameObject();
        entityIdMap.remove(entityId);

        // 从辅助索引中移除（安全删除，避免保留无效引用）
        safeRemoveFromList(entityRidMap, entity.getEntityRid(), gameObject);
        safeRemoveFromList(entityTypeMap, entity.getEntityType(), gameObject);
    }

    private void safeRemoveFromList(Map<String, List<GameObject>> map, String key, GameObject obj) {
        if (key != null && obj != null) {
            List<GameObject> list = map.get(key);
            if (list != null) {
                list.remove(obj);
                // 如果列表为空，移除键以节省内存
                if (list.isEmpty()) {
                    map.remove(key);
                }
            }
        }
    }

    @Override
    public Optional<GameObject> findByEntityId(String entityId) {
        return Optional.ofNullable(entityIdMap.get(entityId));
    }

    @Override
    public List<GameObject> findByEntityRid(String entityRid) {
        List<GameObject> list = entityRidMap.get(entityRid);
        return list == null ? Collections.emptyList() : new ArrayList<>(list);
    }

    @Override
    public List<GameObject> findByEntityType(String entityType) {
        List<GameObject> list = entityTypeMap.get(entityType);
        return list == null ? Collections.emptyList() : new ArrayList<>(list);
    }

    @Override
    public boolean existsByEntityId(String entityId) {
        return entityIdMap.containsKey(entityId);
    }

    // ===== 扩展工具方法（非接口，但方便内部使用） =====

    /** 获取所有已注册的业务实体ID列表 */
    public Set<String> allEntityIds() {
        return new HashSet<>(entityIdMap.keySet());
    }

    /** 获取当前注册的实体总数 */
    public int entityCount() {
        return entityIdMap.size();
    }

    /** 清空所有索引（世界销毁时使用） */
    public void clear() {
        entityIdMap.clear();
        entityRidMap.clear();
        entityTypeMap.clear();
    }
}