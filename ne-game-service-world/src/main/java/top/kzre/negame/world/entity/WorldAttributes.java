package top.kzre.negame.world.entity;

import org.luaj.vm2.Globals;
import top.kzre.neframework.common.util.AttributeKey;

public final class WorldAttributes {
    public static final AttributeKey<EntityManager> ENTITY_MANAGER_KEY =
            AttributeKey.valueOf("entity.manager");
    public static final AttributeKey<Globals> LUA_GLOBAL =
            AttributeKey.valueOf("lua.global");

    private WorldAttributes() {}
}