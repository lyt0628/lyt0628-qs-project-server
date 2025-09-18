package icu.lyt0628.qs.domain.entityfactory;

import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.core.world.GameWorld;
import icu.lyt0628.qs.core.world.components.GameObject;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class EntityContextImpl implements EntityContext {
    private String entityId;
    private String entityRid;
    private String entityType;
    private Entity client;
    private GameWorld world;
    private GameObject gameObject;

}
