package top.kzre.negame.gateway.world.service;

import icu.lyt0628.qs.core.ClientManager;
import icu.lyt0628.qs.core.client.ecs.GameSystemManagerComponent;
import icu.lyt0628.qs.core.domain.combat.CombatEffectManagerComponent;
import icu.lyt0628.qs.core.domain.system.CombatEffectSystem;
import org.springframework.context.ApplicationContext;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.constant.GameStateMachineHeaderKeys;
import top.kzre.negame.game.player.component.PlayerEquipmentComponent;
import top.kzre.negame.gateway.config.ClientEvent;
import top.kzre.negame.gateway.config.ClientState;
import top.kzre.negame.gateway.util.GameStateMachineHolder;
import top.kzre.negame.world.component.GameWorldHolder;
import top.kzre.negame.world.spawn.SpawnServiceImpl;

@Service
public class WorldServiceImpl implements WorldService{

    private final ApplicationContext context;

    public WorldServiceImpl(ApplicationContext context, ClientManager clientManager) {
        this.context = context;
    }

    @Override
    public Mono<Void> enterWorld(Entity client) {
        return Mono.defer(()->{
            GameStateMachineHolder stateMachineHolder = client.requireComponent(GameStateMachineHolder.class);
            StateMachine<ClientState, ClientEvent> stateMachine = stateMachineHolder.getStateMachine();
            // TODO 状态检查

            // 大世界加载任务管理器, 放前面让别的组件获取加载
//            LoadWorldTaskManagerImpl loadManager = addLoadWorldTaskManager(client);

            // Client 的 start/destroy 对应玩家连接和退出游戏
            // enable/disable 对应玩家进出游戏世界.
//            addClientWorldHolderComponent(client);
//            addGameSystemManagerComponent(client);
//            addSpawnServiceComponent(client);
//            addPlayerEquipmentComponent(client);


            return stateMachine.sendEvent(Mono.just(MessageBuilder
                            .withPayload(ClientEvent.TRY_ENTER_WORLD)
                            .setHeader(GameStateMachineHeaderKeys.CLIENT, client)
                            .build()))
                    .then();
        });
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

}
