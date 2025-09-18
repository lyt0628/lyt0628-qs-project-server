package icu.lyt0628.qs.system;


import icu.lyt0628.qs.client.loadworld.LoadWorldTaskManagerImpl;
import icu.lyt0628.qs.client.spawn.SpawnServiceImpl;
import icu.lyt0628.qs.client.util.ClientStateMachineHolder;
import icu.lyt0628.qs.client.util.ClientWorldHolder;
import icu.lyt0628.qs.client.util.LuaEnvHolder;
import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.config.ClientEvent;
import icu.lyt0628.qs.config.ClientState;
import icu.lyt0628.qs.domain.player.PlayerComp;
import icu.lyt0628.qs.domain.player.PlayerEquipmentHolderBehaviour;
import icu.lyt0628.qs.global.ClientManager;
import icu.lyt0628.qs.model.constant.Constants;
import org.springframework.context.ApplicationContext;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 用户服务，因为频率高所以用 Protobuf 协议
 */
@Service
public class ClientLifecycleSystemImpl implements ClientLifecycleSystem {
    private final ApplicationContext context;
    private final ClientManager clientManager;

    public ClientLifecycleSystemImpl(ApplicationContext context, ClientManager clientManager) {
        this.context = context;
        this.clientManager = clientManager;
    }

    @Override
    public Mono<Void> startModules(Entity client) {
        return Mono.defer(()->{
            // 创建 Lua 环境
            LuaEnvHolder luaEnvHolder = context.getBean(LuaEnvHolder.class);
            client.addComponent(luaEnvHolder);
            return luaEnvHolder.initialize(client);
        });
    }

    @Override
    public Mono<Boolean> login(Entity client, String uid, String pwd) {

         Runnable setupPlayerComp = () -> {
            PlayerComp playerComp;
            if (client.containsComponent(PlayerComp.class)) {
                playerComp = client.getComponent(PlayerComp.class);
            } else {
                playerComp = context.getBean(PlayerComp.class);
            }

            playerComp.setPlayerId(Constants.PLAYER_ID_LYT0628);

            if (!client.containsComponent(PlayerComp.class)) {
                client.addComponent(playerComp);
            }
        };

        return  Mono.fromRunnable(setupPlayerComp) // 设置登录数据
                .then(client // 通知状态机
                        .getComponentReactively(ClientStateMachineHolder.class)
                        .map(ClientStateMachineHolder::getStateMachine)
                        .doOnNext(fsm->{
                            var msg = MessageBuilder.withPayload(ClientEvent.Login).build();
                            fsm.sendEvents(Flux.just(msg)).subscribe();
                        }).then(Mono.just(true)));
    }

    @Override
    public Mono<Void> enterWorld(Entity client) {
        return Mono.defer(()->{
            ClientStateMachineHolder stateMachineHolder = client.getComponent(ClientStateMachineHolder.class);
            StateMachine<ClientState, ClientEvent> stateMachine = stateMachineHolder.getStateMachine();
            // TODO 状态不对，返回错误

            // 大世界加载任务管理器, 放前面让别的组件获取加载
            LoadWorldTaskManagerImpl loadManager;
            if(!client.containsComponent(LoadWorldTaskManagerImpl.class)){
                loadManager = context.getBean(LoadWorldTaskManagerImpl.class);
                client.addComponent(loadManager); // 大世界加载进度管理
            }else {
                loadManager = client.getComponent(LoadWorldTaskManagerImpl.class);
                // enable时候建立订阅, 完成工作的时候就立即销毁了
                if(!loadManager.isActive()){
                    loadManager.setActive(true);
                }
            }

            // 大世界服务 Holder
            if(!client.containsComponent(ClientWorldHolder.class)){
                var worldHolder = context.getBean(ClientWorldHolder.class);
                client.addComponent(worldHolder);
            }else {
                var worldHolder = client.getComponent(ClientWorldHolder.class);
                // worldHolder 在激活的时候创建大世界,disable的时候销毁大世界
                // 生命周期多少比客户端短
                if(!worldHolder.isActive()){
                    worldHolder.setActive(true);
                }
            }

            /// 游戏世界的实体管理
//            if(!client.containsComponent(GameEntityManagerImpl.class)){
//                var entryManager = context.getBean(GameEntityManagerImpl.class);
//                client.addComponent(entryManager); // 服务器的世界实体管理
//            }else {
//                // entryManager 启动时候不做什么事情,
//                // 但是退出的时候关闭所有游戏实体,清空map
//                // 这边写为了对称性
//                var entryManager = client.getComponent(GameEntityManagerImpl.class);
//                if (!entryManager.isActive()) {
//                    entryManager.setActive(true);
//                }
//            }

            // 客户端Spawn的消息负责
            if(!client.containsComponent(SpawnServiceImpl.class)){
                var spawnService = context.getBean(SpawnServiceImpl.class);
                client.addComponent(spawnService); // 服务器向客户端 Spawn 的消息接口
            }else {
                // SpawnService 在 enable的时候创建流, disable 的时候销毁订阅
                // disable的时候还会对所有 Spawn 发布 Despawn事件(合并为一个Exit事件)
                var spawnService = client.getComponent(SpawnServiceImpl.class);
                if (!spawnService.isActive()) {
                    spawnService.setActive(true);
                }

            }

            /// 玩家 PlayerEquipment 数据
            if(!client.containsComponent(PlayerEquipmentHolderBehaviour.class)){
                PlayerEquipmentHolderBehaviour playerEquipmentHolder = context.getBean(PlayerEquipmentHolderBehaviour.class);
                client.addComponent(playerEquipmentHolder);
            }


            Mono<Void> changeStateMono = stateMachine.sendEvent(Mono.just(MessageBuilder
                    .withPayload(ClientEvent.EnterWorldSuccess).build())).then();
            return loadManager.initializeWorld() // 进入大世界靠这个消息管理
                    // 然后启动状态机
                    .then(changeStateMono);
        });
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
            ClientStateMachineHolder stateMachineHolder = client.getComponent(ClientStateMachineHolder.class);
            StateMachine<ClientState, ClientEvent> stateMachine = stateMachineHolder.getStateMachine();

            // 什么都不做，当前的资源清理只考虑正常流 TODO 异常处理
            //TODO FIX 客户端状态机失效，ECS模式下没有什么用！因为不能合格的处理异步
            // 虽然异步操作不放到状态机做，但是还是得维护状态机，要不然资源清除的时候，不清楚要清理哪些
            // 最好是全部检查一遍
            // 需要禁用仅仅在大世界中发挥作用的组件


            // 需要禁用仅仅在大世界中发挥作用的组件
            var worldHolder = client.getComponent(ClientWorldHolder.class);
            worldHolder.setActive(false);// 单单持有服务器状态的组件直接 禁用就好，用实体生命周期就能控制
//            var entityManager = client.getComponent(GameEntityManagerImpl.class);
//            entityManager.setActive(false);
            // 拥有对端状态的组件就必须提供额外接口来请求
            // 各个系统必须自己处理自己的清理，用各自系统的生命周期去清理资源更合适
            // 主要应该由实体生命周期来停止消息，有些消息在实体被destroy后就没用了
            // 可以把消息出站放到destroy 生命周期停止，
            // 但是可能造成异常的消息入站，必须依靠实体生命周期释放
            SpawnServiceImpl spawnService = client.getComponent(SpawnServiceImpl.class);
            // 先disable 停止同步
            spawnService.setActive(false);
            // 再销毁当前所有实体
            Mono<Void> destroyEntitiesMono = spawnService.destroyAllEntities();
            Mono<Void> changeStateMono = stateMachine.sendEvent(Mono.just(MessageBuilder
                    .withPayload(ClientEvent.ExitWorld).build())).then();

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
