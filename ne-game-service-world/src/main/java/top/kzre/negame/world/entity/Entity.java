package top.kzre.negame.world.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import top.kzre.neframework.engine.GameWorld;
import top.kzre.neframework.engine.ObjectBehaviourBase;

@Slf4j
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Data
public class Entity extends ObjectBehaviourBase {
    private String entityId;
    private String entityRid;
    private String entityType;

    // 获取所属世界的 EntityManager（延迟查找）
    private EntityManager getEntityManager() {
        GameWorld world = getGameObject().getWorld();
        if (world == null) return null;
        return world.attr(WorldAttributes.ENTITY_MANAGER_KEY).get().orElse(null);
    }

    @Override
    public void start() {
        EntityManager em = getEntityManager();
        if (em != null) {
            em.register(this);
        } else {
            log.error("EntityManager not found in world! Entity[{}] not registered.", entityId);
        }
    }

    @Override
    public void onDestroy() {
        EntityManager em = getEntityManager();
        if (em != null) {
            em.unregister(this);
        }
    }

}