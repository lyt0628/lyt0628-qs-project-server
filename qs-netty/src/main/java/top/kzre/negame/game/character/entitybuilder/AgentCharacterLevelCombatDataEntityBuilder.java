package top.kzre.negame.game.character.entitybuilder;

import icu.lyt0628.qs.engine.GameObject;
import icu.lyt0628.qs.model.constant.EntityTypes;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import top.kzre.negame.game.entity.config.EntityMapping;

@EntityMapping(EntityTypes.AGENT_CHARACTER)
public class AgentCharacterLevelCombatDataEntityBuilder implements EntityBuilder{
    private final AgentCharacterEntityBuilder agentCharacterEntityBuilder;
    private final LevelCombatDataCharacterInitializer levelCombatDataCharacterInitializer;
    public AgentCharacterLevelCombatDataEntityBuilder(AgentCharacterEntityBuilder agentCharacterEntityBuilder, LevelCombatDataCharacterInitializer levelCombatDataCharacterInitializer) {
        this.agentCharacterEntityBuilder = agentCharacterEntityBuilder;
        this.levelCombatDataCharacterInitializer = levelCombatDataCharacterInitializer;
    }

    @Override
    public Mono<GameObject> createEntity(EntityContext meta) {
        return agentCharacterEntityBuilder.createEntity(meta)
                .flatMap(gameObject -> levelCombatDataCharacterInitializer
                        .initialize(gameObject)
                        .then(Mono.just(gameObject)));
    }
}
