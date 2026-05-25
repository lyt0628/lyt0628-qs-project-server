package top.kzre.negame.world.entity;

import lombok.extern.slf4j.Slf4j;
import top.kzre.neframework.engine.GameObject;
import top.kzre.negame.world.ecs.ComponentKey;
import top.kzre.negame.world.ecs.ComponentTypeRegistry;
import top.kzre.negame.world.ecs.EcsComponent;
import top.kzre.negame.world.ecs.EcsComponentManager;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 统一的实体管理器，同时实现业务实体（Entity）管理和 ECS 组件管理。
 * 业务实体和 ECS 组件共用相同的 entityId，确保实体生命周期统一。
 * <p>
 * ECS 查询基于 {@link ComponentKey} 和 {@link BitSet} 实现，类型安全且高效。
 */
@Slf4j
public class EntityManagerImpl implements EntityManager, EcsComponentManager {

    // ===================== 业务实体索引 =====================
    private final Map<String, GameObject> entityIdMap = new ConcurrentHashMap<>();
    private final Map<String, List<GameObject>> entityRidMap = new ConcurrentHashMap<>();
    private final Map<String, List<GameObject>> entityTypeMap = new ConcurrentHashMap<>();

    // ===================== ECS 索引 =====================
    private final ComponentTypeRegistry registry;
    // 实体内部索引：entityId -> 内部 id（在列表中的位置）
    private final Map<String, Integer> entityIndexMap = new ConcurrentHashMap<>();
    // 内部 id -> entityId
    private final List<String> entityIdList = new ArrayList<>();
    // 每个实体的组件位掩码（基于全局 BitSet）
    private final List<BitSet> entityMasks = new ArrayList<>();

    // 组件存储：组件类型 -> 位索引（在 componentListList 中的位置）
    private final Map<Class<? extends EcsComponent>, Integer> componentTypeIndexMap = new ConcurrentHashMap<>();
    // 每个组件类型的实例列表，按内部实体 id 对齐
    private final List<List<EcsComponent>> componentListList = new ArrayList<>();

    public EntityManagerImpl(ComponentTypeRegistry registry) {
        this.registry = registry;
    }

    // ===================== EntityManager 实现 =====================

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

        // 如果已存在，则替换旧的 GameObject（同时更新辅助索引）
        if (entityIdMap.containsKey(entityId)) {
            log.warn("EntityId [{}] already registered, replacing old GameObject: {} with new: {}",
                    entityId, entityIdMap.get(entityId).getId(), gameObject.getId());
            GameObject old = entityIdMap.get(entityId);
            if (entity.getGameObject() == old) {
                log.warn("dulplicate register. with same gameobject.");
            }else {
                log.error("dulplicate register. with different gameobject.");
                // 从旧索引中移除

                String oldRid = entity.getEntityRid(); // 注意：这里获取旧实体的 rid 需要谨慎，可以从 Entity 组件获取
                // 简便处理：直接覆盖，并更新 rid/type 索引
                entityIdMap.put(entityId, gameObject);
                // 更新 rid 映射
                Optional.ofNullable(entity.getEntityRid()).ifPresent(rid -> {
                    entityRidMap.computeIfAbsent(rid, k -> new ArrayList<>()).add(gameObject);
                });
                Optional.ofNullable(entity.getEntityType()).ifPresent(type -> {
                    entityTypeMap.computeIfAbsent(type, k -> new ArrayList<>()).add(gameObject);
                });
            }
            return;
        }

        String entityRid = entity.getEntityRid();
        String entityType = entity.getEntityType();

        entityIdMap.put(entityId, gameObject);
        entityRidMap.computeIfAbsent(entityRid, k -> new ArrayList<>()).add(gameObject);
        entityTypeMap.computeIfAbsent(entityType, k -> new ArrayList<>()).add(gameObject);

        // 同步 ECS 索引
        syncEcsEntity(entityId);
    }

    @Override
    public void unregister(Entity entity) {
        String entityId = entity.getEntityId();
        if (entityId == null) return;

        GameObject gameObject = entity.getGameObject();
        entityIdMap.remove(entityId);
        safeRemoveFromList(entityRidMap, entity.getEntityRid(), gameObject);
        safeRemoveFromList(entityTypeMap, entity.getEntityType(), gameObject);

        // 清理 ECS 索引
        cleanupEcsEntity(entityId);
    }

    @Override
    public GameObject unregister(String entityId) {
        var gameObject =  entityIdMap.remove(entityId);
        var entity = gameObject.requireComponent(Entity.class);
        safeRemoveFromList(entityRidMap, entity.getEntityRid(), gameObject);
        safeRemoveFromList(entityTypeMap, entity.getEntityType(), gameObject);
        // 清理 ECS 索引
        cleanupEcsEntity(entityId);
        return gameObject;
    }

    private void safeRemoveFromList(Map<String, List<GameObject>> map, String key, GameObject obj) {
        if (key != null && obj != null) {
            List<GameObject> list = map.get(key);
            if (list != null) {
                list.remove(obj);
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
        return new ArrayList<>(entityRidMap.getOrDefault(entityRid, Collections.emptyList()));
    }

    @Override
    public List<GameObject> findByEntityType(String entityType) {
        return new ArrayList<>(entityTypeMap.getOrDefault(entityType, Collections.emptyList()));
    }

    @Override
    public boolean existsByEntityId(String entityId) {
        return entityIdMap.containsKey(entityId);
    }

    @Override
    public Set<String> allEntityIds() {
        return new HashSet<>(entityIdMap.keySet());
    }

    @Override
    public List<GameObject> getAllGameObjects() {
        return new ArrayList<>(entityIdMap.values());
    }

    // ===================== EcsComponentManager 实现 =====================

    @Override
    public void addEcsComponent(String entityId, EcsComponent component) {
        Integer id = entityIndexMap.get(entityId);
        if (id == null) {
            throw new IllegalArgumentException("Entity not found in ECS index: " + entityId);
        }

        Class<? extends EcsComponent> compClass = component.getClass();
        ComponentKey<?> key = registry.getKey(compClass);
        if (key == null) {
            throw new IllegalStateException(
                    "Component type not globally registered. Define a ComponentKey in EcsConfig: " + compClass.getName());
        }

        // 确保内部存储有该类型的位置
        Integer typeIdx = componentTypeIndexMap.computeIfAbsent(compClass, cls -> {
            int idx = componentListList.size();
            componentListList.add(new ArrayList<>());
            return idx;
        });

        BitSet entityMask = entityMasks.get(id);
        if (entityMask.intersects(key.maskBits())) {
            throw new IllegalStateException("Component already exists for entity: " + entityId);
        }

        // 更新掩码
        entityMask.or(key.maskBits());

        // 存储组件实例
        List<EcsComponent> list = componentListList.get(typeIdx);
        while (list.size() <= id) {
            list.add(null);
        }
        list.set(id, component);
    }

    @Override
    public void removeEcsComponent(String entityId, ComponentKey<?> key) {
        Integer id = entityIndexMap.get(entityId);
        if (id == null) return;

        entityMasks.get(id).andNot(key.maskBits());

        Integer typeIdx = componentTypeIndexMap.get(key.componentClass());
        if (typeIdx != null) {
            List<EcsComponent> list = componentListList.get(typeIdx);
            if (id < list.size()) {
                list.set(id, null);
            }
        }
    }

    @Override
    public boolean hasEcsComponent(String entityId, ComponentKey<?> key) {
        Integer id = entityIndexMap.get(entityId);
        if (id == null) return false;
        return entityMasks.get(id).intersects(key.maskBits());
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T extends EcsComponent> Optional<T> getEcsComponent(String entityId, ComponentKey<T> key) {
        Integer id = entityIndexMap.get(entityId);
        if (id == null) return Optional.empty();

        Integer typeIdx = componentTypeIndexMap.get(key.componentClass());
        if (typeIdx == null) return Optional.empty();

        List<EcsComponent> list = componentListList.get(typeIdx);
        if (id < list.size()) {
            return Optional.ofNullable((T) list.get(id));
        }
        return Optional.empty();
    }

    @Override
    public List<String> queryEntities(ComponentKey<?>... keys) {
        if (keys.length == 0) return Collections.emptyList();

        // 构建需求掩码
        BitSet required = new BitSet();
        for (ComponentKey<?> key : keys) {
            ComponentKey<?> registered = registry.getKey(key.componentClass());
            if (registered == null) return Collections.emptyList();
            required.or(registered.maskBits());
        }

        if (required.isEmpty()) return Collections.emptyList();

        List<String> result = new ArrayList<>();
        for (int i = 0; i < entityMasks.size(); i++) {
            BitSet entityMask = entityMasks.get(i);
            // 检查 entityMask 是否包含 required 的所有位
            BitSet temp = (BitSet) entityMask.clone();
            temp.and(required);
            if (temp.equals(required)) {
                result.add(entityIdList.get(i));
            }
        }
        return result;
    }

    @Override
    public void removeEcsComponent(String entityId, Class<? extends EcsComponent> componentClass) {
        ComponentKey<?> key = registry.getKey(componentClass);
        if (key != null) {
            removeEcsComponent(entityId, key);
        }
    }

    @Override
    public boolean hasEcsComponent(String entityId, Class<? extends EcsComponent> componentClass) {
        ComponentKey<?> key = registry.getKey(componentClass);
        if (key == null) {
            return false;
        }
        return hasEcsComponent(entityId, key);
    }

    @Override
    public <T extends EcsComponent> Optional<T> getEcsComponent(String entityId, Class<T> componentClass) {
        ComponentKey<T> key = registry.getKey(componentClass);
        if (key == null) {
            return Optional.empty();
        }
        return getEcsComponent(entityId, key);
    }

    @SafeVarargs
    @Override
    public final List<String> queryEntities(Class<? extends EcsComponent>... componentClasses) {
        if (componentClasses.length == 0) {
            return Collections.emptyList();
        }
        ComponentKey<?>[] keys = new ComponentKey<?>[componentClasses.length];
        for (int i = 0; i < componentClasses.length; i++) {
            ComponentKey<?> key = registry.getKey(componentClasses[i]);
            if (key == null) {
                return Collections.emptyList();
            }
            keys[i] = key;
        }
        return queryEntities(keys);
    }

    // ===================== ECS 索引同步 =====================

    private void syncEcsEntity(String entityId) {
        if (!entityIndexMap.containsKey(entityId)) {
            int id = entityMasks.size();
            entityMasks.add(new BitSet());
            entityIndexMap.put(entityId, id);
            entityIdList.add(entityId);
            // 为所有已注册的组件类型扩展一行（置 null）
            for (List<EcsComponent> list : componentListList) {
                list.add(null);
            }
        }
    }

    private void cleanupEcsEntity(String entityId) {
        Integer id = entityIndexMap.remove(entityId);
        if (id == null) return;
        // 清除掩码
        entityMasks.get(id).clear();
        // 清除所有组件实例
        for (List<EcsComponent> list : componentListList) {
            if (id < list.size()) {
                list.set(id, null);
            }
        }
    }
}