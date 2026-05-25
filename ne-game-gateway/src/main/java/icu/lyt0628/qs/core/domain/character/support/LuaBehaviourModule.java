package icu.lyt0628.qs.core.domain.character.support;

import icu.lyt0628.qs.core.domain.GameEntity;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.jse.CoerceJavaToLua;
import org.springframework.statemachine.StateMachine;
import top.kzre.neframework.engine.GameWorld;
import top.kzre.neframework.engine.KinematicCharacterController;
import top.kzre.neframework.engine.Transform;
import top.kzre.negame.world.component.LuaEnvHolder;

/**
 * Lua 实现的 行为模组
 */
public class LuaBehaviourModule extends BehaviourModule {

    private final LuaValue action1;
    private final LuaValue action2;
    private final LuaValue action3;
    private final LuaValue action4;
    private final LuaValue action5;
    private final LuaValue action6;
    private final LuaValue updateModule;
    private final LuaValue shutdownModule;
    private final LuaTable scopedEnv;
    private final LuaValue module;

    protected LuaBehaviourModule(GameEntity entity, Transform transform, KinematicCharacterController characterController, StateMachine<String, String> stateMachine, LuaEnvHolder luaEnvHolder, BehaviourExtensionView behaviourExtensionView, String moduleId, GameWorld world) {
        super(entity, transform, characterController, stateMachine, behaviourExtensionView, world);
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

        /// 获取函数实现
        action1 = module.get("action1");
        action2 = module.get("action2");
        action3 = module.get("action3");
        action4 = module.get("action4");
        action5 = module.get("action5");
        action6 = module.get("action6");

        updateModule = module.get("update");
        shutdownModule = module.get("shutdown");
    }


    @Override
    public void onModuleUpdate() {
        super.onModuleUpdate();
        /// 执行Lua 脚本
        if (updateModule != null) {
            updateModule.call(module);
        }
    }

    @Override
    protected void shutdownModule() {
        if (shutdownModule != null) {
            shutdownModule.call(module);
        }
    }

    @Override
    public void action1() {
        if (action1 != null) {
            action1.call(module);
        }
    }

    @Override
    public void action2() {
        if (action2 != null) {
            action2.call(module);
        }

    }

    @Override
    public void action3() {
        if (action3 != null) {
            action3.call(module);
        }

    }

    @Override
    public void action4() {
        if (action4 != null) {
            action4.call(module);
        }

    }

    @Override
    public void action5() {
        if (action5 != null) {
            action5.call(module);
        }

    }

    @Override
    public void action6() {
        if (action6 != null) {
            action6.call(module);
        }
    }

    @Override
    public void setContext(Object context) {
        scopedEnv.set("context", CoerceJavaToLua.coerce(context));
    }
}
