package icu.lyt0628.qs.domain.character.view.support;

import icu.lyt0628.qs.client.util.LuaEnvHolder;
import icu.lyt0628.qs.constant.IntCode;
import icu.lyt0628.qs.core.world.components.KinematicCharacterController;
import icu.lyt0628.qs.core.world.components.Transform;
import icu.lyt0628.qs.domain.GameEntity;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.jse.CoerceJavaToLua;
import org.springframework.statemachine.StateMachine;

/**
 * Lua 实现的 行为模组
 */
public class LuaBehaviourModule extends BehaviourModule{

    private final LuaValue action1;
    private final LuaValue action2;
    private final LuaValue action3;
    private final LuaValue action4;
    private final LuaValue action5;
    private final LuaValue action6;
    private final LuaValue onModuleUpdate;
    private final LuaTable scopedEnv;

    protected LuaBehaviourModule(GameEntity entity, Transform transform, KinematicCharacterController characterController, StateMachine<String, String> stateMachine, LuaEnvHolder luaEnvHolder, BehaviourModuleProvider moduleProvider) {
        super(entity, transform, characterController, stateMachine, moduleProvider);
        var luaEnv = luaEnvHolder.getLuaEnv();

        /// 创建沙盒环境
        scopedEnv = new LuaTable();

        LuaTable meta = new LuaTable();
        meta.set("__index", luaEnv);
        scopedEnv.setmetatable(meta);
        /// 加载沙盒函数
        scopedEnv.set("self", CoerceJavaToLua.coerce(this));


        /// TODO 加载脚本
        luaEnv.load(luaEnvHolder.getScript("lmw_katana"), /*mode*/"t",
                /* chunkName */"lmw_katana",
                /* environment */scopedEnv).call(scopedEnv);

        /// 获取函数实现
        action1 = scopedEnv.get("action1");
        action2 = scopedEnv.get("action2");
        action3 = scopedEnv.get("action3");
        action4 = scopedEnv.get("action4");
        action5 = scopedEnv.get("action5");
        action6 = scopedEnv.get("action6");

        onModuleUpdate = scopedEnv.get("onModuleUpdate");
    }



    @Override
    public void onModuleUpdate() {
        /// 执行Lua 脚本
        if(onModuleUpdate != null){
            onModuleUpdate.call();
        }
    }

    @Override
    public int action1() {
        if(action1 != null){
            return action1.call().toint();
        }
        return IntCode.CODE_SUCCESS;
    }

    @Override
    public int action2() {
        if(action2 != null){
            return action2.call().toint();
        }

        return IntCode.CODE_SUCCESS;
    }

    @Override
    public int action3() {
        if(action3 != null){
            return action3.call(scopedEnv).toint();
        }
        return IntCode.CODE_SUCCESS;
    }

    @Override
    public int action4() {
        if(action4 != null){
            return action4.call(scopedEnv).toint();
        }
        return IntCode.CODE_SUCCESS;
    }

    @Override
    public int action5() {
        if(action5 != null){
            return action5.call(scopedEnv).toint();
        }
        return IntCode.CODE_SUCCESS;
    }

    @Override
    public int action6() {

        if(action6 != null){
            return action6.call(scopedEnv).toint();
        }
        return IntCode.CODE_SUCCESS;
    }
}
