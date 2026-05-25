package top.kzre.negame.game.character.entitybuilder;

import icu.lyt0628.qs.core.domain.character.agent.AgentCharacter;
import icu.lyt0628.qs.core.domain.character.agent.AgentCharacterInitializer;
import icu.lyt0628.qs.core.domain.character.agent.AgentCharacterModel;
import icu.lyt0628.qs.core.service.AgentCharacterService;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import top.kzre.neframework.engine.GameObject;

import java.util.Map;
import java.util.Optional;

@Component
public class AgentCharacterEntityBuilder implements EntityBuilder {
    private final AgentCharacterInitializer agentCharacterInitializer;
    private final PrefabEntityBuilder prefabEntityBuilder;
    private final AgentCharacterService agentCharacterService;

    public AgentCharacterEntityBuilder(AgentCharacterInitializer agentCharacterInitializer, PrefabEntityBuilder prefabEntityBuilder, AgentCharacterService agentCharacterService) {
        this.agentCharacterInitializer = agentCharacterInitializer;
        this.prefabEntityBuilder = prefabEntityBuilder;
        this.agentCharacterService = agentCharacterService;
    }

    @Override
    public Mono<GameObject> createEntity(EntityContext meta) {
        return prefabEntityBuilder.createEntity(meta)
                .flatMap(gameObject ->
                        agentCharacterInitializer.initialize(gameObject)
                                .then(Mono.defer(() -> agentCharacterService.getAgentCharacterInstance(meta.getEntityRid())
                                        .flatMap(agentCharacterInstance -> {
                                            // 角色属性
                                            String characterId = agentCharacterInstance.characterId();
                                            int level = agentCharacterInstance.level();

                                            // 控制脚本
                                            Map<String, String> actions = agentCharacterInstance.actions();
                                            String script = agentCharacterInstance.script();

                                            Optional<AgentCharacter> characterOptional = gameObject.findComponent(AgentCharacter.class);
                                            if (characterOptional.isEmpty()) {
                                                return Mono.error(new Exception());
                                            }
                                            AgentCharacter agentCharacter = characterOptional.get();
                                            AgentCharacterModel agentCharacterModel = new AgentCharacterModel();
                                            agentCharacterModel.setCharacterId(characterId);
                                            agentCharacterModel.setLevel(level);
                                            agentCharacter.construct(agentCharacterModel);

                                            // TODO 行动和控制脚本的加载，目前先使用客户端的逻辑

                                            return Mono.just(true);
                                        })))
                                .then(Mono.just(gameObject)));

    }

}
