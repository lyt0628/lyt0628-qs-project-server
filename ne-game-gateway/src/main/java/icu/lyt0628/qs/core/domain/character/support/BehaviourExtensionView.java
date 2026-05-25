package icu.lyt0628.qs.core.domain.character.support;


import icu.lyt0628.qs.core.domain.GameEntity;
import icu.lyt0628.qs.core.domain.character.CharacterCreationContext;
import icu.lyt0628.qs.core.domain.character.CharacterInitializationContext;
import icu.lyt0628.qs.core.domain.util.ClientHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineBuilder;
import org.springframework.stereotype.Component;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.engine.*;
import top.kzre.negame.gateway.util.ClientEntityUtils;
import top.kzre.negame.world.component.LuaEnvHolder;

import java.util.ArrayList;
import java.util.List;

/**
 * TODO 服务器的 Lua 脚本集成
 * TODO 拓展，使用 Lua 编写行为视图
 */
@Slf4j
@Component
@Scope("prototype")
public class BehaviourExtensionView extends ObjectBehaviourBase
        implements BehaviourView, BehaviourModuleProvider {

    public static final String STATE_BEHAVIOUR_EXTENSION = "STATE_BEHAVIOUR_EXTENSION";
    public static final String EVENT_BEHAVIOUR_EXTENSION_BEGIN_CONTROL = "EVENT_BEHAVIOUR_EXTENSION_BEGIN_CONTROL";
    private final List<BehaviourModule> behaviourModules = new ArrayList<>();
    private final ApplicationContext applicationContext;
    private Transform transform;
    private KinematicCharacterController characterController;
    private GameEntity entity;
    private StateMachine<String, String> stateMachine;
    private LuaEnvHolder luaEnvHolder;

    public BehaviourExtensionView(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * 注册 STATE_BEHAVIOUR_EXTENSION 状态
     */
    @Override
    public void onBuildCharacter(CharacterCreationContext context) throws Exception {
        StateMachineBuilder.Builder<String, String> stateMachineBuilder = context.getStateMachineBuilder();
        stateMachineBuilder.configureStates()
                .withStates()
                .state(STATE_BEHAVIOUR_EXTENSION, CharacterLocomotionView.EVENT_DIE);
    }

    @Override
    public void onCharacterInitialized(CharacterInitializationContext context) {
        stateMachine = context.getStateMachine();

        /// start 在构建完成之后才会启动，所以这些组件只能在 行为视图生命周期根据约定获取
        // weapon 之类的行为模组在构建时候就会创建,这时候go还没有start,无法直接注入生命周期,其他组件还好
        GameObject gameObject = getGameObject();
        transform = gameObject.getTransform();
        characterController = gameObject.getOrAddComponent(KinematicCharacterController.class, KinematicCharacterController::new);
        entity = gameObject.requireComponent(GameEntity.class);

        // 唯独 client 是在一开始就必须注入的
        ClientHolder clientHolder = gameObject.requireComponent(ClientHolder.class);
        Entity client = clientHolder.getClient();
        luaEnvHolder = client.getOrAddComponent(LuaEnvHolder.class, () -> {
            LuaEnvHolder luaEnv = applicationContext.getBean(LuaEnvHolder.class);
            luaEnv.initialize().subscribe();
            return luaEnv;
        });
    }


    @Override
    public void update() {
        behaviourModules.stream()
                .filter(BehaviourModule::isEnabled)
                .forEach(BehaviourModule::onModuleUpdate);
    }

    @Override
    public BehaviourModuleSpec getBehaviourModule(String moduleId) {
        ClientHolder clientHolder = getGameObject().requireComponent(ClientHolder.class);
        Entity client = clientHolder.getClient();
        GameWorld world = ClientEntityUtils.getWorld(client);
        var module = new LuaBehaviourModule(entity, transform,
                characterController, stateMachine, luaEnvHolder, this, moduleId, world);

        behaviourModules.add(module);

        return module;
    }


    public void removeBehaviourModule(BehaviourModuleSpec module) {
        if (module instanceof BehaviourModule behaviourModule) {
            behaviourModules.remove(behaviourModule);
        }
    }
}
