package icu.lyt0628.qs.domain.character.view.support;

import icu.lyt0628.qs.client.util.LuaEnvHolder;
import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.core.world.components.KinematicCharacterController;
import icu.lyt0628.qs.core.world.components.ObjectBehaviourBase;
import icu.lyt0628.qs.core.world.components.Transform;
import icu.lyt0628.qs.domain.GameEntity;
import icu.lyt0628.qs.domain.character.domain.generic.config.factory.CharacterCreationContext;
import icu.lyt0628.qs.domain.character.domain.generic.config.factory.CharacterInitializationContext;
import icu.lyt0628.qs.domain.util.ClientHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Scope;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineBuilder;
import org.springframework.stereotype.Component;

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

    private Transform transform;
    private KinematicCharacterController characterController;
    private GameEntity entity;
    private StateMachine<String, String> stateMachine;

    private final List<BehaviourModule> behaviourModules = new ArrayList<>();
    private LuaEnvHolder luaEnvHolder;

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
        characterController = gameObject.getComponent(KinematicCharacterController.class);
        entity = gameObject.getComponent(GameEntity.class);

        // 唯独 client 是在一开始就必须注入的
        ClientHolder clientHolder = gameObject.getComponent(ClientHolder.class);
        Entity client = clientHolder.getClient();
        luaEnvHolder = client.getComponent(LuaEnvHolder.class);
    }


    @Override
    public void update() {
        behaviourModules.stream()
                .filter(BehaviourModule::isEnabled)
                .forEach(BehaviourModule::onModuleUpdate);
    }

    @Override
    public BehaviourModuleSpec require(String moduleId) {
        // 现在有两个环境，一个是Spring 的 定时调度，一个是 Netty 的事件循环线程
        // 我们约定只有在大世界中才使用 Lua 环境就不会产生竞争了
        var module = new LuaBehaviourModule(entity, transform,
                characterController, stateMachine, luaEnvHolder, this);
        behaviourModules.add(module);

        return module;
    }

    @Override
    public void release(BehaviourModuleSpec module) {
        if(module instanceof BehaviourModule behaviourModule){
            behaviourModules.remove(behaviourModule);
        }
    }
}
