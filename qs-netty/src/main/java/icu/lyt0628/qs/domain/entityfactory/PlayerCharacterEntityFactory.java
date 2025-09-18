package icu.lyt0628.qs.domain.entityfactory;

import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.GameEntity;
import icu.lyt0628.qs.domain.player.PlayerComp;
import icu.lyt0628.qs.domain.player.PlayerEquipmentHolderBehaviour;
import icu.lyt0628.qs.domain.player.PlayerStateRuntimePersister;
import icu.lyt0628.qs.repo.PlayerStateRepo;
import icu.lyt0628.qs.service.PlayerStateService;
import icu.lyt0628.qs.system.PlayerEquipmentSystem;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * 构建 GenericCharacter
 * 队伍的设定是重要的，毕竟角色才是 RPG 的核心
 * 王道 RPG 必须得有队伍，
 * 但不希望 向流水 RPG 那样换角色，不如 队友都向像大哥一样使用
 * AI
 */
@Component
public class PlayerCharacterEntityFactory implements EntityFactory {

    private final GenericCaracterEntityFactory genericCaracterEntityFactory;
    private final ApplicationContext context;
    private final PlayerStateRepo playerStateRepo;
    private final PlayerStateService playerStateService;
    private final PlayerEquipmentSystem playerEquipmentSystem;
    public PlayerCharacterEntityFactory(GenericCaracterEntityFactory genericCaracterEntityFactory, ApplicationContext context, PlayerStateRepo playerStateRepo, PlayerStateService playerStateService, PlayerEquipmentSystem playerEquipmentSystem) {
        this.genericCaracterEntityFactory = genericCaracterEntityFactory;
        this.context = context;
        this.playerStateRepo = playerStateRepo;
        this.playerStateService = playerStateService;
        this.playerEquipmentSystem = playerEquipmentSystem;
    }

    @Override
    public Mono<Void> initializeEntity(EntityContext meta) {

        /// 对于玩家 EntryId 就是玩家id
        return genericCaracterEntityFactory.initializeEntity(meta)
                .then(Mono.defer(()->{
                    GameObject gameObject = meta.getGameObject();


                    /// 设置玩家运行时状态
                    gameObject.addComponent(context.getBean(PlayerStateRuntimePersister.class));

                    /// 设置玩家系统信息
                    Entity client = meta.getClient();
                    // 设置玩家状态
                    PlayerComp playerComp = client.getComponent(PlayerComp.class);
                    playerComp.setActiveCharacter(gameObject.getComponent(GameEntity.class));


                    PlayerEquipmentHolderBehaviour playerEquipmentHolder = client.getComponent(PlayerEquipmentHolderBehaviour.class);

                    return playerEquipmentSystem.initialize(client, gameObject);

                }));
    }


}
