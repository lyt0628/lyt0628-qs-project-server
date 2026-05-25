package icu.lyt0628.qs.core.client.ecs;

import icu.lyt0628.qs.core.ComponentBase;
import icu.lyt0628.qs.core.service.WorldManager;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.engine.GameWorld;
import top.kzre.neframework.engine.GameWorldListenerAdapter;
import top.kzre.negame.world.component.GameWorldHolder;

import java.util.*;

/**
 * 注册大世界回调，提供ECS模式
 */
@Component
@Scope("prototype")
public class GameSystemManagerComponent extends ComponentBase implements GameSystemManager {
    private final GameSystemManagerComponentGameWorldListener listener = new GameSystemManagerComponentGameWorldListener();
    private final List<GameSystem> systems = new ArrayList<>();

    // 实体映射
    private final Map<String, Integer> entityMap = new HashMap<>();          // 外部ID -> 内部索引
    private final List<String> entityIdList = new ArrayList<>();             // 内部索引 -> 外部ID

    // 组件类型注册：组件类 -> 位索引（从0开始递增）
    private final Map<Class<? extends GameComponent>, Integer> componentIndexMap = new HashMap<>();
    // 每个组件类型对应的数据列表，索引与实体内部ID对齐
    private final List<List<GameComponent>> componentListList = new ArrayList<>();

    // 每个实体的组件位集合（BitSet）
    private final List<BitSet> entityMasks = new ArrayList<>();

    private final ApplicationContext applicationContext;

    public GameSystemManagerComponent(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @Override
    public void onStart() {
        Entity client = getEntity();
        GameWorldHolder worldHolder = client.getOrAddComponent(GameWorldHolder.class, () -> new GameWorldHolder(applicationContext.getBean(WorldManager.class)));
        GameWorld world = worldHolder.getWorld();
        world.addListener(listener);
    }

    @Override
    public void onDisable() {
        // 清空所有数据，退出世界时调用
        entityMap.clear();
        entityIdList.clear();
        componentIndexMap.clear();
        componentListList.clear();
        entityMasks.clear();
    }

    @Override
    public void onDestroy() {
        Entity client = getEntity();
        GameWorldHolder worldHolder = client.requireComponent(GameWorldHolder.class);
        GameWorld world = worldHolder.getWorld();
        world.removeListener(listener);
        systems.clear();
    }

    private void updateGameSystem(long timeStep) {
        float deltaTime = timeStep / 1000f;
        for (GameSystem system : systems) {
            if (system.isEnabled()) {
                system.update(deltaTime);
            }
        }
    }

    @Override
    public void registerSystem(GameSystem system) {
        if (system != null) {
            this.systems.add(system);
            system.init(this);
        }
    }

    @Override
    public void unregisterSystem(GameSystem system) {
        if (system != null && this.systems.remove(system)) {
            system.destroy();
        }
    }

    @Override
    public boolean existEntity(String entityId) {
        return entityMap.containsKey(entityId);
    }

    @Override
    public void createEntity(String entityId) {
        if (entityMap.containsKey(entityId)) {
            throw new IllegalArgumentException("Entity already exists: " + entityId);
        }
        int id = entityMasks.size();
        entityMasks.add(new BitSet());                 // 每个实体一个新BitSet
        entityMap.put(entityId, id);
        entityIdList.add(entityId);
        // 为每个已注册的组件列表扩展一个 null 占位
        for (List<GameComponent> list : componentListList) {
            list.add(null);
        }
    }

    @Override
    public void destroyEntity(String entityId) {
        Integer id = entityMap.remove(entityId);
        if (id == null) {
            return; // 实体不存在
        }
        // 清除实体的组件掩码（所有位归零）
        BitSet mask = entityMasks.get(id);
        if (mask != null) {
            mask.clear();
        }
        // 清除每个组件列表中该实体对应的数据
        for (List<GameComponent> list : componentListList) {
            if (id < list.size()) {
                list.set(id, null);
            }
        }
        // 注意：entityIdList 中的对应条目保留（索引不变），
        // 但 entityMap 已移除，外部无法再通过 entityId 访问该实体。
        // 后续新创建的实体将获得递增的索引，不会重用已删除的索引。
    }

    @Override
    public void registerComponent(Class<? extends GameComponent> clazz) {
        if (componentIndexMap.containsKey(clazz)) {
            return; // 已注册
        }
        int index = componentListList.size();  // 新组件的位索引
        componentIndexMap.put(clazz, index);
        componentListList.add(new ArrayList<>());
    }

    @Override
    public void addComponent(String entityId, GameComponent gameComponent) {
        Integer id = entityMap.get(entityId);
        if (id == null) {
            throw new IllegalArgumentException("Entity not found: " + entityId);
        }
        Class<?> compClass = gameComponent.getClass();
        Integer bitIndex = componentIndexMap.get(compClass);
        if (bitIndex == null) {
            throw new IllegalArgumentException("Component type not registered: " + compClass);
        }
        List<GameComponent> list = componentListList.get(bitIndex);
        // 确保列表长度足够
        while (list.size() <= id) {
            list.add(null);
        }
        if (list.get(id) != null) {
            throw new IllegalStateException("Component already exists for entity: " + entityId);
        }
        list.set(id, gameComponent);
        // 更新实体的位集合
        entityMasks.get(id).set(bitIndex);
    }

    @Override
    public boolean hasComponent(String entityId, Class<?> requiredType) {
        Integer id = entityMap.get(entityId);
        if (id == null) return false;
        Integer bitIndex = componentIndexMap.get(requiredType);
        if (bitIndex == null) return false;
        return entityMasks.get(id).get(bitIndex);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T getComponent(String entityId, Class<T> requiredType) {
        Integer id = entityMap.get(entityId);
        if (id == null) return null;
        Integer bitIndex = componentIndexMap.get(requiredType);
        if (bitIndex == null) return null;
        List<GameComponent> list = componentListList.get(bitIndex);
        if (list == null || list.size() <= id) return null;
        return (T) list.get(id);
    }

    @Override
    public List<String> query(Class<?> requiredType) {
        Integer bitIndex = componentIndexMap.get(requiredType);
        if (bitIndex == null) {
            return Collections.emptyList();
        }
        List<String> result = new ArrayList<>();
        for (int i = 0; i < entityMasks.size(); i++) {
            if (entityMasks.get(i).get(bitIndex)) {
                result.add(entityIdList.get(i));
            }
        }
        return result;
    }

    /**
     * 查询同时拥有所有指定组件类型的实体ID列表。
     *
     * @param requiredTypes 所需的组件类型列表
     * @return 实体外部ID列表
     */
    @SafeVarargs
    @Override
    public final List<String> queryAll(Class<?>... requiredTypes) {
        if (requiredTypes.length == 0) {
            return Collections.emptyList();
        }
        // 收集所需组件的位索引
        int[] bitIndices = new int[requiredTypes.length];
        for (int i = 0; i < requiredTypes.length; i++) {
            Integer idx = componentIndexMap.get(requiredTypes[i]);
            if (idx == null) {
                return Collections.emptyList();
            }
            bitIndices[i] = idx;
        }
        List<String> result = new ArrayList<>();
        outer:
        for (int i = 0; i < entityMasks.size(); i++) {
            BitSet mask = entityMasks.get(i);
            for (int bit : bitIndices) {
                if (!mask.get(bit)) {
                    continue outer;
                }
            }
            result.add(entityIdList.get(i));
        }
        return result;
    }

    private class GameSystemManagerComponentGameWorldListener extends GameWorldListenerAdapter {
        @Override
        public void afterUpdate(GameWorld world, long timeStep) {
            GameSystemManagerComponent.this.updateGameSystem(timeStep);
        }
    }
}