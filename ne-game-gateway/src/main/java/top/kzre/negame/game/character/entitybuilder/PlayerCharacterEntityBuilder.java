package top.kzre.negame.game.character.entitybuilder;

import icu.lyt0628.qs.core.domain.character.generic.GenericCharacterBehaviour;
import icu.lyt0628.qs.core.domain.character.generic.GenericCharacterInitializer;
import icu.lyt0628.qs.core.domain.character.generic.GenericCharacterModelImpl;
import icu.lyt0628.qs.core.domain.util.PlayerStateRuntimePersister;
import icu.lyt0628.qs.core.service.player.PlayerCharacterService;
import icu.lyt0628.qs.core.service.player.PlayerEquipmentService;
import icu.lyt0628.qs.core.service.player.PlayerStateService;
import top.kzre.neframework.engine.GameObject;
import icu.lyt0628.qs.repo.PlayerStateRepo;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.game.player.component.PlayerEquipmentComponent;
import top.kzre.negame.game.player.component.PlayerSessionComponent;
import top.kzre.negame.gateway.util.ClientEntityUtils;

import java.util.Optional;

/**
 * 构建 GenericCharacter
 * 队伍的设定是重要的，毕竟角色才是 RPG 的核心
 * 王道 RPG 必须得有队伍，
 * 但不希望 向流水 RPG 那样换角色，不如 队友都向像大哥一样使用
 * AI
 */
@Component
public class PlayerCharacterEntityBuilder implements EntityBuilder {

    private final GenericCharacterInitializer genericCharacterInitializer;
    private final PrefabEntityBuilder prefabEntityBuilder;
    private final PlayerCharacterService playerCharacterService;
    private final ApplicationContext context;
    private final PlayerStateService playerStateService;
    private final PlayerEquipmentService playerEquipmentService;
    public PlayerCharacterEntityBuilder(GenericCharacterInitializer genericCharacterInitializer, PrefabEntityBuilder prefabEntityBuilder, PlayerCharacterService playerCharacterService, ApplicationContext context, PlayerStateRepo playerStateRepo, PlayerStateService playerStateService, PlayerEquipmentService playerEquipmentService) {
        this.genericCharacterInitializer = genericCharacterInitializer;
        this.prefabEntityBuilder = prefabEntityBuilder;
        this.playerCharacterService = playerCharacterService;
        this.context = context;
        this.playerStateService = playerStateService;
        this.playerEquipmentService = playerEquipmentService;
    }

    @Override
    public Mono<GameObject> createEntity(EntityContext meta) {

        /// 对于玩家 EntryId 就是玩家id
        return prefabEntityBuilder.createEntity(meta)
                .flatMap(gameObject -> genericCharacterInitializer.initialize(gameObject)
                                .then(Mono.defer(()->{
//                                    gameObject.addComponent(context.getBean(MoveSyncSender.class));
                                    /// 设置玩家运行时状态
                                    gameObject.addComponent(context.getBean(PlayerStateRuntimePersister.class));

                                    /// 设置玩家系统信息
                                    Entity client = meta.getClient();
                                    // 设置玩家状态
                                    PlayerSessionComponent playerComp = client.requireComponent(PlayerSessionComponent.class);
//                                    playerComp.setCharacter(gameObject);

                                    Optional<String> playerOpt = ClientEntityUtils.findPlayerId(client);
                                    if(playerOpt.isEmpty()){
                                        return Mono.error(new Exception());
                                    }
                                    String playerId = playerOpt.get();

                                    String characterId = "samurai";
                                    // 初始化等级和战斗数据 TODO 玩家单独计算
                                    Mono<Void> characterMono = playerCharacterService.getOrCreatePlayerCharacter(playerId, characterId)
                                            .doOnNext(playerCharacter -> {
                                                int level = playerCharacter.getLevel();
                                                Optional<GenericCharacterBehaviour> genericCharacterOptional = gameObject.findComponent(GenericCharacterBehaviour.class);
                                                if (genericCharacterOptional.isEmpty()) {
                                                    throw new RuntimeException();
                                                }
                                                GenericCharacterBehaviour genericCharacterBehaviour = genericCharacterOptional.get();
                                                GenericCharacterModelImpl genericCharacterModel = new GenericCharacterModelImpl(characterId, level);
                                                genericCharacterBehaviour.construct(genericCharacterModel);
                                            }).then();
                                    PlayerEquipmentComponent playerEquipmentComponent = client.getOrAddComponent(PlayerEquipmentComponent.class, ()->new PlayerEquipmentComponent());
//                                    Mono<Void> equipMono = playerEquipmentService.restorePlayerEquipment(client, gameObject);

                                    return characterMono
//                                            .then(equipMono)
                                            .then(Mono.just(gameObject));
                                })));
    }


}
