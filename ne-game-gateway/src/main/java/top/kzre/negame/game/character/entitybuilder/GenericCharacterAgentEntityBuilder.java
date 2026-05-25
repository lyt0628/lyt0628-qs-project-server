package top.kzre.negame.game.character.entitybuilder;

import icu.lyt0628.qs.core.domain.agent.GenericAgent;
import icu.lyt0628.qs.core.domain.agent.GenericAgentBehaviour;
import icu.lyt0628.qs.core.domain.agent.GenericAgentControllerModule;
import icu.lyt0628.qs.core.domain.agent.LuaGenericAgentControllerModule;
import icu.lyt0628.qs.core.domain.character.generic.GenericCharacterBehaviour;
import icu.lyt0628.qs.core.domain.character.generic.GenericCharacterInitializer;
import icu.lyt0628.qs.core.domain.character.generic.GenericCharacterModelImpl;
import icu.lyt0628.qs.core.domain.item.WeaponFactoryFacade;
import icu.lyt0628.qs.core.service.GenericCharacterService;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import top.kzre.neframework.engine.GameObject;
import top.kzre.negame.game.player.component.PlayerSessionComponent;
import top.kzre.negame.world.component.LuaEnvHolder;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Component
public class GenericCharacterAgentEntityBuilder implements EntityBuilder {
    private final GenericCharacterInitializer genericCharacterInitializer;
    private final GenericCharacterService genericCharacterService;
    private final PrefabEntityBuilder prefabEntityBuilder;
    private final WeaponFactoryFacade weaponFactoryFacade;

    public GenericCharacterAgentEntityBuilder(GenericCharacterInitializer genericCharacterInitializer, GenericCharacterService genericCharacterService, PrefabEntityBuilder prefabEntityBuilder, WeaponFactoryFacade weaponFactoryFacade) {
        this.genericCharacterInitializer = genericCharacterInitializer;
        this.genericCharacterService = genericCharacterService;
        this.prefabEntityBuilder = prefabEntityBuilder;
        this.weaponFactoryFacade = weaponFactoryFacade;
    }

    @Override
    public Mono<GameObject> createEntity(EntityContext meta) {
        return prefabEntityBuilder.createEntity(meta)
                .flatMap(gameObject -> genericCharacterInitializer.initialize(gameObject)
                        .then(Mono.defer(() -> genericCharacterService.getGenericCharacterByEntityRid(meta.getEntityRid())
                                .flatMap(character -> {
                                    Optional<GenericCharacterBehaviour> genericCharacterBehaviourOptional = gameObject.findComponent(GenericCharacterBehaviour.class);
                                    if (genericCharacterBehaviourOptional.isEmpty()) {
                                        throw new RuntimeException();
                                    }
                                    GenericCharacterBehaviour genericCharacterBehaviour = genericCharacterBehaviourOptional.get();
                                    GenericCharacterModelImpl genericCharacterModel = new GenericCharacterModelImpl(character.getCharacterId(), character.getLevel());
                                    genericCharacterBehaviour.construct(genericCharacterModel);

                                    // 添加控制组件
                                    // 确保所需组件存在
                                    if (!gameObject.containsComponent(GenericAgent.class)) {
                                        gameObject.addComponent(new GenericAgentBehaviour());
                                    }

                                    // 添加控制脚本

                                    top.kzre.neframework.core.Entity client = meta.getClient();
                                    LuaEnvHolder luaEnvHolder = client.requireComponent(LuaEnvHolder.class);
                                    PlayerSessionComponent playerModel = client.requireComponent(PlayerSessionComponent.class);

                                    GenericAgentControllerModule agentController;
                                    agentController = new LuaGenericAgentControllerModule(character.getScript(),
                                            luaEnvHolder, weaponFactoryFacade, playerModel);
                                    gameObject.addComponent(agentController);

                                    CompletableFuture<Void> initFuture = agentController.initialize();
                                    return Mono.fromFuture(initFuture);
                                }).then(Mono.just(gameObject)))));
    }
}
