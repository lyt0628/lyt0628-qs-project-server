package icu.lyt0628.qs.core.domain.agent;

import icu.lyt0628.qs.core.domain.item.WeaponFactoryFacade;
import lombok.extern.slf4j.Slf4j;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.jse.CoerceJavaToLua;
import org.luaj.vm2.lib.jse.CoerceLuaToJava;
import top.kzre.negame.abstraction.player.PlayerSession;
import top.kzre.negame.world.component.LuaEnvHolder;

import java.util.concurrent.CompletableFuture;

@Slf4j
public class LuaGenericAgentControllerModule extends GenericAgentControllerModule {
    private final String moduleId;
    private final LuaEnvHolder luaEnvHolder;
    private final LuaTable scopedEnv;
    private final LuaValue module;

    private final LuaValue luaInit;
    private final LuaValue luaStart;
    private final LuaValue luaUpdate;
    private CompletableFuture<Void> initialization;

    public LuaGenericAgentControllerModule(String moduleId, LuaEnvHolder luaEnvHolder, WeaponFactoryFacade weaponFactoryFacade, PlayerSession playerData) {
        super(weaponFactoryFacade, playerData);

        this.moduleId = moduleId;
        this.luaEnvHolder = luaEnvHolder;

        var luaEnv = luaEnvHolder.getLuaEnv();

        /// 创建沙盒环境
        scopedEnv = new LuaTable();

        LuaTable meta = new LuaTable();
        meta.set("__index", luaEnv);
        scopedEnv.setmetatable(meta);
        /// 加载沙盒函数
        scopedEnv.set("sandbox", CoerceJavaToLua.coerce(this));

        module = luaEnv.load(luaEnvHolder.getScript(moduleId),
                /* chunkName */moduleId,
                /*mode*/"t",
                /* environment */scopedEnv).call(scopedEnv);

        luaInit = module.get("init");
        luaStart = module.get("start");
        luaUpdate = module.get("update");

    }

    @Override
    public void update() {
        if (initialization == null || !initialization.isDone()) {
            return;
        }
        if (luaUpdate != null) {
            luaUpdate.call(module);
        }
    }


    @Override
    public CompletableFuture<Void> initialize() {

        var initFuture = doInitialize();
        if (luaStart != null) {
            initialization = initFuture.thenAccept((ignored) -> {
                luaStart.call(module);
            });
        } else {
            initialization = initFuture;
        }

        return initialization;
    }

    @SuppressWarnings("unchecked")
    private CompletableFuture<Void> doInitialize() {
        if (luaInit != null) {
            // 调用 Lua 函数，获取返回值（可能有多值，取第一个）
            LuaValue result = luaInit.call(module).arg1();

            // 如果返回 nil，直接返回已完成的 future
            if (result.isnil()) {
                return CompletableFuture.completedFuture(null);
            }

            // 将 Lua 值转换为 Java 的 CompletableFuture
            // 这里假设 luaInit 返回的确实是 CompletableFuture 对象
            return (CompletableFuture<Void>) CoerceLuaToJava.coerce(result, CompletableFuture.class);
        }

        // 如果 luaInit 为 null，返回一个已完成的 future
        return CompletableFuture.completedFuture(null);
    }
}
