package icu.lyt0628.qs.core.service;


import icu.lyt0628.qs.core.client.GameWorldHolder;
import top.kzre.negame.config.ClientEvent;
import top.kzre.negame.config.ClientState;
import icu.lyt0628.qs.core.ClientManager;

import icu.lyt0628.qs.core.client.LuaEnvHolder;
import icu.lyt0628.qs.core.client.ecs.GameSystemManagerComponent;
import icu.lyt0628.qs.core.client.loadworld.LoadWorldTaskManagerImpl;
import icu.lyt0628.qs.core.client.spawn.SpawnServiceImpl;
import icu.lyt0628.qs.core.domain.combat.CombatEffectManagerComponent;
import icu.lyt0628.qs.core.domain.system.CombatEffectSystem;
import org.springframework.context.ApplicationContext;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.constant.GameStateMachineHeaderKeys;
import top.kzre.negame.game.player.component.PlayerEquipmentComponent;
import top.kzre.negame.game.player.component.PlayerSessionComponent;
import top.kzre.negame.game.player.domain.DefaultPlayer;

/**
 * 用户服务，因为频率高所以用 Protobuf 协议
 */
@Service
public class ClientLifecycleServiceImpl implements ClientLifecycleService {
    private final ApplicationContext context;
    private final ClientManager clientManager;

    public ClientLifecycleServiceImpl(ApplicationContext context, ClientManager clientManager) {
        this.context = context;
        this.clientManager = clientManager;

    }

    @Override
    public Mono<Void> startModules(Entity client) {
        return Mono.defer(()->{
            // 创建 Lua 环境
            LuaEnvHolder luaEnvHolder = context.getBean(LuaEnvHolder.class);
            client.addComponent(luaEnvHolder);
            return luaEnvHolder.initialize();
        });
    }

    @Override
    public Mono<Boolean> login(Entity client, String uid, String pwd) {

         var setupPlayerComp = Mono.defer(() -> {
             PlayerSessionComponent playerComp =
                     client.getOrAddComponent(PlayerSessionComponent.class, PlayerSessionComponent::new);
             return playerComp.login(new DefaultPlayer(uid));
         });

        return  setupPlayerComp // 设置登录数据
                .then(client // 通知状态机
                        .getComponentReactively(top.kzre.negame.util.GameStateMachineHolder.class)
                        .map(top.kzre.negame.util.GameStateMachineHolder::getStateMachine)
                        .doOnNext(fsm->{
                            var connected = MessageBuilder.withPayload(ClientEvent.HAS_CONNECTED).build();
                            var hasLogin = MessageBuilder.withPayload(ClientEvent.HAS_LOGIN).build();
                            fsm.sendEvents(Flux.just(connected, hasLogin)).subscribe();
                        }).then(Mono.just(true)));
    }

    @Override
    public Mono<Void> enterWorld(Entity client) {
        return Mono.defer(()->{
            top.kzre.negame.util.GameStateMachineHolder stateMachineHolder = client.requireComponent(top.kzre.negame.util.GameStateMachineHolder.class);
            StateMachine<ClientState, ClientEvent> stateMachine = stateMachineHolder.getStateMachine();
            // TODO 状态检查

            // 大世界加载任务管理器, 放前面让别的组件获取加载
//            LoadWorldTaskManagerImpl loadManager = addLoadWorldTaskManager(client);

            // Client 的 start/destroy 对应玩家连接和退出游戏
            // enable/disable 对应玩家进出游戏世界.
            addClientWorldHolderComponent(client);
            addGameSystemManagerComponent(client);
            addSpawnServiceComponent(client);
            addPlayerEquipmentComponent(client);


            return stateMachine.sendEvent(Mono.just(MessageBuilder
                    .withPayload(ClientEvent.TRY_ENTER_WORLD)
                    .setHeader(GameStateMachineHeaderKeys.CLIENT, client)
                            .build()))
                    .then();
        });
    }

    private LoadWorldTaskManagerImpl addLoadWorldTaskManager(Entity client) {
        LoadWorldTaskManagerImpl loadManager;
        if(!client.containsComponent(LoadWorldTaskManagerImpl.class)){
            loadManager = context.getBean(LoadWorldTaskManagerImpl.class);
            client.addComponent(loadManager); // 大世界加载进度管理
        }else {
            loadManager = client.requireComponent(LoadWorldTaskManagerImpl.class);
            // enable时候建立订阅, 完成工作的时候就立即销毁了
            if(!loadManager.isActive()){
                loadManager.setActive(true);
            }
        }
        return loadManager;
    }

    private void addPlayerEquipmentComponent(Entity client) {
        // TODO 作为 ecs 实现
        if(!client.containsComponent(PlayerEquipmentComponent.class)){
            client.addComponent(context.getBean(PlayerEquipmentComponent.class));
        }
    }

    private void addSpawnServiceComponent(Entity client) {
        SpawnServiceImpl spawnService = client.getOrAddComponent(SpawnServiceImpl.class, () -> context.getBean(SpawnServiceImpl.class));
        if (!spawnService.isActive()) {
            spawnService.setActive(true);
        }
    }

    private void addClientWorldHolderComponent(Entity client) {
        GameWorldHolder worldHolder = client.getOrAddComponent(GameWorldHolder.class, () -> context.getBean(GameWorldHolder.class));
        if(!worldHolder.isActive()){
            worldHolder.setActive(true);
        }
    }

    private void addGameSystemManagerComponent(Entity client) {
        GameSystemManagerComponent systemMgr = client.getOrAddComponent(GameSystemManagerComponent.class, () -> {
            GameSystemManagerComponent systemManager = context.getBean(GameSystemManagerComponent.class);
            // 这里注册常见的系统
            systemManager.registerComponent(CombatEffectManagerComponent.class);
            systemManager.registerSystem(context.getBean(CombatEffectSystem.class));
            return systemManager;
        });

        if(!systemMgr.isActive()){
            systemMgr.setActive(true);
        }
    }

    /**
     * 需要清理的资源主要是在大世界中有效的服务
     * 比较难办的是处理服务器和客户端状态
     * 像这样消息实体一共有两个方向，但是实体组件只提供一个销毁行动
     * 我们必须先停止发送，再停止接收，要不会报异常
     * 直接destroy 的话就会同时释放发送和接收，立马就会出异常了
     * 一个做法是标记状态，忽略异常，优先是简单，缺点是除了错难找
     * 这么准备消息，
     * 首先客户端向服务器发起请求，请求退出大世界，服务器受到请求后开退出
     * 世界的消息，
     * 首先停止自己的发送，这个责任给谁呢???需要独立与实体的消息生命周期
     * 一个选择使用接口标记来提供消息生命周期
     */
    @Override
    public Mono<Void> exitWorld(Entity client) {
        return Mono.defer(()->{
            top.kzre.negame.util.GameStateMachineHolder stateMachineHolder = client.requireComponent(top.kzre.negame.util.GameStateMachineHolder.class);
            StateMachine<ClientState, ClientEvent> stateMachine = stateMachineHolder.getStateMachine();

            // 什么都不做，当前的资源清理只考虑正常流 TODO 异常处理
            //TODO FIX 客户端状态机失效，ECS模式下没有什么用！因为不能合格的处理异步
            // 虽然异步操作不放到状态机做，但是还是得维护状态机，要不然资源清除的时候，不清楚要清理哪些
            // 最好是全部检查一遍
            // 需要禁用仅仅在大世界中发挥作用的组件


            // 需要禁用仅仅在大世界中发挥作用的组件
            var worldHolder = client.requireComponent(GameWorldHolder.class);
            worldHolder.setActive(false);// 单单持有服务器状态的组件直接 禁用就好，用实体生命周期就能控制
//            var entityManager = client.getComponent(GameEntityManagerImpl.class);
//            entityManager.setActive(false);
            // 拥有对端状态的组件就必须提供额外接口来请求
            // 各个系统必须自己处理自己的清理，用各自系统的生命周期去清理资源更合适
            // 主要应该由实体生命周期来停止消息，有些消息在实体被destroy后就没用了
            // 可以把消息出站放到destroy 生命周期停止，
            // 但是可能造成异常的消息入站，必须依靠实体生命周期释放
            SpawnServiceImpl spawnService = client.requireComponent(SpawnServiceImpl.class);
            // 先disable 停止同步
            spawnService.setActive(false);
            // 再销毁当前所有实体
            Mono<Void> destroyEntitiesMono = spawnService.destroyAllEntities();
            Mono<Void> changeStateMono = stateMachine.sendEvent(Mono.just(MessageBuilder
                    .withPayload(ClientEvent.TRY_EXIT_WORLD).build())).then();

            return Flux.concat(
                            // 先关闭状态服务
                            destroyEntitiesMono)
                    // 最后改变客户端状态机
                    .then(changeStateMono);
        });
    }

    @Override
    public Mono<Void> quitGame(Entity client) {
        return Mono.fromRunnable(()->{
            // Client 就是所有资源的根引用，移除对它的引用
            // 整个资源就应该被 GC 回收了， 内部通过组件生命周期释放非托管资源
            clientManager.unregisterClient(client); // 最重要的非托管资源就是定时任务了，务必记得关闭
        });
    }
}
