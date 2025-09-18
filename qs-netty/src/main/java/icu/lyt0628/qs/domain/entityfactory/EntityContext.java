package icu.lyt0628.qs.domain.entityfactory;

import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.core.world.GameWorld;
import icu.lyt0628.qs.core.world.components.GameObject;

public interface EntityContext {
    String getEntityId();
    String getEntityRid();
    String getEntityType();
    Entity getClient();
    GameWorld getWorld();
    GameObject getGameObject();
}