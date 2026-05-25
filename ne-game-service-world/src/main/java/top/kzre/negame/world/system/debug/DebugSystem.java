package top.kzre.negame.world.system.debug;

import lombok.extern.slf4j.Slf4j;
import top.kzre.neframework.engine.GameObject;
import top.kzre.neframework.engine.GameWorld;
import top.kzre.negame.world.ecs.GameSystem;
import top.kzre.negame.world.ecs.WorldSystemManager;
import top.kzre.negame.world.entity.EntityManager;
import top.kzre.negame.world.entity.WorldAttributes;

import java.util.List;

import static top.kzre.negame.world.constant.EcsComponentKeys.DEBUG_MESSAGE;
import static top.kzre.negame.world.constant.EcsComponentKeys.DEBUG_TAG;

@Slf4j
public class DebugSystem implements GameSystem {

    private boolean enabled = true;
    private WorldSystemManager manager;
    private EntityManager entityManager;
    private int tickCount = 0;
    private int tagPrintInterval = 60; // 每60帧打印一次标记实体状态

    @Override
    public void init(WorldSystemManager manager, GameWorld world) {
        this.manager = manager;
        this.entityManager = world.attr(WorldAttributes.ENTITY_MANAGER_KEY)
                .get().orElseThrow();
    }

    @Override
    public void update(float deltaTime) {
        tickCount++;

        // 处理一次性消息
        List<String> msgEntities = manager.queryEcsEntities(DEBUG_MESSAGE);
        for (String entityId : msgEntities) {
            manager.getEcsComponent(entityId, DEBUG_MESSAGE).ifPresent(msg -> {
                log.info("[DEBUG-MSG] entity={}, msg={}", entityId, msg.getMessage());
                manager.removeEcsComponent(entityId, DEBUG_MESSAGE);
            });
        }

        // 周期性打印标记实体状态
        if (tickCount % tagPrintInterval == 0) {
            List<String> taggedEntities = manager.queryEcsEntities(DEBUG_TAG);
            for (String entityId : taggedEntities) {
                GameObject go = entityManager.findByEntityId(entityId).orElse(null);
                if (go != null) {
                    log.info("[DEBUG-TAG] entity={}, pos={}, rot={}",
                            entityId,
                            go.getTransform().getPosition(),
                            go.getTransform().getRotation()
                    );
                } else {
                    log.info("[DEBUG-TAG] entity={} (no GameObject)", entityId);
                }
            }
        }
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void setTagPrintInterval(int interval) {
        this.tagPrintInterval = interval;
    }
}