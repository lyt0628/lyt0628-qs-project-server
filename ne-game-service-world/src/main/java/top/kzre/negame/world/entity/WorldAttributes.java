package top.kzre.negame.world.entity;

import top.kzre.neframework.common.util.AttributeKey;
import top.kzre.neframework.simplemessager.Messager;
import top.kzre.negame.world.ecs.EcsComponentManager;
import top.kzre.negame.world.world.WorldInstance;
import top.kzre.negame.world.world.WorldMeta;
import top.kzre.negame.world.world.WorldThreadScheduler;

public final class WorldAttributes {
    public static final AttributeKey<EntityManager> ENTITY_MANAGER_KEY = AttributeKey.valueOf("entity.manager");
    public static final AttributeKey<EcsComponentManager> ECS_COMPONENT_MANAGER_KEY =
            AttributeKey.valueOf("ecs.component.manager");
    public static final AttributeKey<Object> LUA_GLOBAL = AttributeKey.valueOf("lua.global");
    public static final AttributeKey<WorldThreadScheduler> WORLD_SCHEDULER_KEY = AttributeKey.valueOf("world.scheduler");
    public static final AttributeKey<WorldMeta> WORLD_META_KEY = AttributeKey.valueOf("world.meta");
    public static final AttributeKey<Messager> MESSAGER = AttributeKey.valueOf("world.messager");
    public static final AttributeKey<WorldInstance> WORLD_INSTANCE =
            AttributeKey.valueOf("world.instance");

    private WorldAttributes() {
    }
}