package icu.lyt0628.qs.core.client;

import icu.lyt0628.negame.core.combat.AttackContext;
import icu.lyt0628.negame.core.combat.DamageFunc;
import icu.lyt0628.qs.api.events.DamageResultEvent;
import icu.lyt0628.qs.config.NEServerConfig;
import icu.lyt0628.qs.constant.LuaGlobalNames;
import icu.lyt0628.qs.core.ComponentBase;
import icu.lyt0628.qs.core.client.spawn.EntityManager;
import icu.lyt0628.qs.core.domain.combat.AttackResult;
import icu.lyt0628.qs.core.domain.combat.DamageFuncs;
import icu.lyt0628.qs.core.domain.combat.SimpleAttackContext;
import icu.lyt0628.qs.engine.GameWorld;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.OneArgFunction;
import org.luaj.vm2.lib.ResourceFinder;
import org.luaj.vm2.lib.VarArgFunction;
import org.luaj.vm2.lib.ZeroArgFunction;
import org.luaj.vm2.lib.jse.CoerceJavaToLua;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import top.kzre.neframework.core.Entity;
import top.kzre.negame.game.combat.service.CombatService;
import top.kzre.negame.util.ClientEntityUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;


/**
 * Lua 环境 Holder, 一个客户端享用独立的 Lua 环境
 */
@Slf4j
@Getter
@Component
@Scope("prototype")
public class LuaEnvHolder extends ComponentBase {
    private final Globals luaEnv;
    private final NEServerConfig config;
    private final CombatService combatService;
    private final LuaValue luaCombatSystem;
    private ExternalFileResourceFinder scriptFinder;
    private top.kzre.neframework.core.Entity client;
    /**
     * 构造器注入 Lua 环境
     */
    public LuaEnvHolder(Globals luaEnv, NEServerConfig config, CombatService combatService) {
        this.luaEnv = luaEnv;
        this.config = config;
        this.combatService = combatService;

        luaCombatSystem = CoerceJavaToLua.coerce(combatService);
    }

    /**
     * 初始化 Lua 环境。 加载 全局 Lua 模块 之类的。
     * 需要读取外部脚本文件，所以异步
     */
    public Mono<Void> initialize(){

        // 指定到哪里查找 Lua 模块
        return Mono.fromRunnable(()->{

            bindLogFunction();
            scriptFinder = new ExternalFileResourceFinder(config.getLuaScriptPath());
            luaEnv.finder = scriptFinder;

            // TODO 绑定全局 Lua 环境
            setupCombatModule();

            File luaInitScript = Paths.get(config.getLuaScriptPath(), "init.lua").toFile();

            // 加载初始化脚本
            try {
                luaEnv.load(new FileInputStream(luaInitScript.getPath()),
                        /*chunkName*/ "init",
                        /*mode, t 文本模式*/ "t",
                        /*lua 环境，这里不用沙盒，加载到全局环境中*/luaEnv
                ).call();
            } catch (FileNotFoundException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public void onStart() {
        this.client = getEntity();
    }

    public InputStream getScript(String module){
        String filename ;
        if(!module.endsWith(".lua")){
            filename = module + ".lua";
        }else {
            filename = module;
        }
        return scriptFinder.findResource(filename);
    }

    private void setupCombatModule() {

        top.kzre.neframework.core.Entity client =  getEntity();

        /// 获取当前帧与上一帧的时间差距，如果无法获取时间差，返回 0
        luaEnv.set(LuaGlobalNames.FUNC_S_GET_DELTA_TIME, new ZeroArgFunction() {
            @Override
            public LuaValue call() {
                if(client.containsComponent(GameWorldHolder.class)){
                    GameWorldHolder worldHolder = client.requireComponent(GameWorldHolder.class);
                    GameWorld world = worldHolder.getWorld();
                    if(world!=null) {
                        return LuaValue.valueOf(world.getDeltaTime());
                    }
                }
                return LuaValue.valueOf(0);
            }
        });

        // 不能直接绑定System
        // 调用一次攻击计算
        luaEnv.set("S_Attack", new VarArgFunction() {
            @SuppressWarnings("unchecked")
            @Override
            public Varargs invoke(Varargs args) {
                String entityId = args.checkjstring(1);
                List<String> targetIds = (List<String>) args.checkuserdata(2);
                AttackContext context = (AttackContext) args.checkuserdata(3);
                combatService.attack(client, entityId, targetIds.toArray(new String[0]), context).subscribe();

                return LuaValue.NIL;
            }
        });


        LuaTable  ne = new LuaTable();
        luaEnv.set("ne", ne);
        // 获取或创建 combat 模块
        LuaTable combat = new LuaTable();
        ne.set("combat", combat);
        // 创建 api 子表（用于存放函数）
        LuaTable  combatApi = new LuaTable();
        combat.set("api", combatApi);

        // 攻击（自动使用当前客户端连接）
        combatApi.set("attack", new VarArgFunction() {
            @SuppressWarnings("unchecked")
            @Override
            public Varargs invoke(Varargs args) {
                String entityId = args.checkjstring(1);
                List<String> targetIds = (List<String>) args.checkuserdata(2);
                AttackContext context = (AttackContext) args.checkuserdata(3);
                Entity client = getEntity();
                EntityManager entityMgr = client.requireComponent(EntityManager.class);

                // 调用战斗服务，获取攻击结果流
                Flux<AttackResult> resultFlux = combatService.attack(client, entityId,
                        targetIds.toArray(new String[0]), context);

                // 在 Java 侧订阅，自动推送给相关客户端
                resultFlux.subscribe(
                        result -> {
                            // 推送给攻击者
                            if (result.sourceId() != null) {
                                entityMgr.getEntity(result.sourceId()).ifPresent(go -> {
                                    ClientEntityUtils.getEventFacade(go)
                                            .send(DamageResultEvent.create(result))
                                            .subscribe();
                                });
                            }
                            // 推送给受击者
//                            entityMgr.getEntity(result.targetId()).ifPresent(go -> {
//                                ClientEntityUtils.getEventFacade(go)
//                                        .request(Mono.just(AttackResultEvent.create(result)))
//                                        .subscribe();
//                            });
                        },
                        error -> log.error("Attack {} failed", entityId, error)
                );

                return LuaValue.NIL;  // 无返回值，Lua 调用即结束
            }
        });

        // 伤害公式工具表
        LuaTable damageFuncs = new LuaTable();
        damageFuncs.set("attackPowerPercent", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue arg) {
                float multiplier = arg.tofloat();
                return LuaValue.userdataOf(DamageFuncs.attackPowerPercent(multiplier));
            }
        });
        damageFuncs.set("fixedDamage", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue arg) {
                float value = arg.tofloat();
                return LuaValue.userdataOf(DamageFuncs.fixedDamage(value));
            }
        });
        damageFuncs.set("attackMinusDefense", new ZeroArgFunction() {
            @Override
            public LuaValue call() {
                return LuaValue.userdataOf(DamageFuncs.attackMinusDefense());
            }
        });
        damageFuncs.set("maxHealthPercent", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue arg) {
                float multiplier = arg.tofloat();
                return LuaValue.userdataOf(DamageFuncs.maxHealthPercent(multiplier));
            }
        });
        combat.set("damageFuncs", damageFuncs);


        combat.set("AttackContext", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue damageFunc) {
                DamageFunc func = (DamageFunc) damageFunc.checkuserdata(DamageFunc.class);
                AttackContext ctx = new SimpleAttackContext(func);
                return LuaValue.userdataOf(ctx);
            }
        });




    }

    private void bindLogFunction() {
        LuaTable logTable = new LuaTable();
        logTable.set("info", new VarArgFunction() {
            @Override
            public Varargs invoke(Varargs args) {
                // 获取Lua传入的参数并拼接成字符串
                var s = buildLuaLogString(args);
                log.info(s);
                return LuaValue.NIL;
            }
        });
        logTable.set("warn", new VarArgFunction() {
            @Override
            public Varargs invoke(Varargs args) {
                // 获取Lua传入的参数并拼接成字符串
                var s = buildLuaLogString(args);
                log.warn(s);
                return LuaValue.NIL;
            }
        });
        logTable.set("error", new VarArgFunction() {
            @Override
            public Varargs invoke(Varargs args) {
                // 获取Lua传入的参数并拼接成字符串
                var s = buildLuaLogString(args);
                log.error(s);
                return LuaValue.NIL;
            }
        });
        logTable.set("debug", new VarArgFunction() {
            @Override
            public Varargs invoke(Varargs args) {
                // 获取Lua传入的参数并拼接成字符串
                var s = buildLuaLogString(args);
                log.debug(s);
                return LuaValue.NIL;
            }
        });

        // 将log表注册到全局环境
        luaEnv.set("log", logTable);
    }

    private static String buildLuaLogString(Varargs args) {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= args.narg(); i++) {
            sb.append(args.arg(i).toString());
            if (i < args.narg()) sb.append(" ");
        }
        return sb.toString();
    }

    /**
     * 从资源目录下的 scripts 子目录下士
     */
    private static class ExternalFileResourceFinder implements ResourceFinder {
        private final File baseDir;

        public ExternalFileResourceFinder(String baseDirPath) {
            this.baseDir = new File(baseDirPath);
            if (!this.baseDir.isDirectory()) {
                throw new IllegalArgumentException("路径不是目录: " + baseDirPath);
            }
        }

        @Override
        public InputStream findResource(String filename) {
            return findFileRecursively(baseDir, filename);
        }

        private InputStream findFileRecursively(File dir, String targetFilename) {
            for (File file : Objects.requireNonNull(dir.listFiles())) {
                if (file.isDirectory()) {
                    InputStream in = findFileRecursively(file, targetFilename);
                    if (in != null) {
                        return in;
                    }
                } else if (file.getName().equals(targetFilename)) {
                    try {
                        return new FileInputStream(file);
                    } catch (FileNotFoundException e) {
                        // 文件存在但无法打开
                        return null;
                    }
                }
            }
            return null;
        }
    }
}
