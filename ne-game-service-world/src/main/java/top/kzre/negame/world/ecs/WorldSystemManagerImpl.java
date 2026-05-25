package top.kzre.negame.world.ecs;

import lombok.extern.slf4j.Slf4j;
import top.kzre.neframework.engine.GameObject;
import top.kzre.neframework.engine.GameWorld;

import top.kzre.negame.world.entity.EntityManager;
import top.kzre.negame.world.entity.WorldAttributes;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

@Slf4j
public class WorldSystemManagerImpl implements WorldSystemManager {

    private final GameWorld gameWorld;
    private final EcsComponentManager ecsManager;
    private final List<GameSystem> systems = new CopyOnWriteArrayList<>();

    public WorldSystemManagerImpl(GameWorld gameWorld, EcsComponentManager ecsManager) {
        this.gameWorld = gameWorld;
        this.ecsManager = ecsManager;
    }

    // ======================== 系统生命周期 ========================
    @Override
    public void registerSystem(GameSystem system) {
        if (system != null) {
            systems.add(system);
            system.init(this, gameWorld);
            log.info("System registered: {}", system.getClass().getSimpleName());
        }
    }

    @Override
    public void unregisterSystem(GameSystem system) {
        if (system != null && systems.remove(system)) {
            system.destroy();
            log.info("System unregistered: {}", system.getClass().getSimpleName());
        }
    }

    public void updateSystems(long timeStepMs) {
        float delta = timeStepMs / 1000f;
        for (GameSystem sys : systems) {
            if (sys.isEnabled()) {
                try {
                    sys.update(delta);
                } catch (Exception e) {
                    log.error("Error updating system {}", sys.getClass().getSimpleName(), e);
                }
            }
        }
    }

    public void destroyAll() {
        systems.forEach(GameSystem::destroy);
        systems.clear();
    }


    // ======================== ECS 组件操作（委托给 EcsComponentManager） ========================
    @Override
    public void addEcsComponent(String entityId, EcsComponent component) {
        ecsManager.addEcsComponent(entityId, component);
    }

    @Override
    public void removeEcsComponent(String entityId, ComponentKey<?> key) {
        ecsManager.removeEcsComponent(entityId, key);
    }

    @Override
    public boolean hasEcsComponent(String entityId, ComponentKey<?> key) {
        return ecsManager.hasEcsComponent(entityId, key);
    }

    @Override
    public <T extends EcsComponent> Optional<T> getEcsComponent(String entityId, ComponentKey<T> key) {
        return ecsManager.getEcsComponent(entityId, key);
    }


    @Override
    public List<String> queryEcsEntities(ComponentKey<?>... keys) {
        return ecsManager.queryEntities(keys);
    }

    @Override
    public void removeEcsComponent(String entityId, Class<? extends EcsComponent> componentClass) {
        ecsManager.removeEcsComponent(entityId, componentClass);
    }

    @Override
    public boolean hasEcsComponent(String entityId, Class<? extends EcsComponent> componentClass) {
        return ecsManager.hasEcsComponent(entityId, componentClass);
    }

    @Override
    public <T extends EcsComponent> Optional<T> getEcsComponent(String entityId, Class<T> componentClass) {
        return ecsManager.getEcsComponent(entityId, componentClass);
    }

    @SafeVarargs
    @Override
    public final List<String> queryEcsEntities(Class<? extends EcsComponent>... componentClasses) {
        return ecsManager.queryEntities(componentClasses);
    }
}