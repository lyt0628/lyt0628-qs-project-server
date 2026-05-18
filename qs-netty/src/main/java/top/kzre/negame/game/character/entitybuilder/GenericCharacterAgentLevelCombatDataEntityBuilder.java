package top.kzre.negame.game.character.entitybuilder;

import icu.lyt0628.qs.engine.GameObject;
import icu.lyt0628.qs.model.constant.EntityTypes;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import top.kzre.negame.game.entity.config.EntityMapping;

@EntityMapping(EntityTypes.GENERIC_CHARACTER_AGENT)
public class GenericCharacterAgentLevelCombatDataEntityBuilder implements EntityBuilder{
    private final GenericCharacterAgentEntityBuilder genericCharacterAgentEntityBuilder;
    private final LevelCombatDataCharacterInitializer levelCombatDataCharacterInitializer;
    public GenericCharacterAgentLevelCombatDataEntityBuilder(GenericCharacterAgentEntityBuilder genericCharacterAgentEntityBuilder, LevelCombatDataCharacterInitializer levelCombatDataCharacterInitializer) {
        this.genericCharacterAgentEntityBuilder = genericCharacterAgentEntityBuilder;
        this.levelCombatDataCharacterInitializer = levelCombatDataCharacterInitializer;
    }

    @Override
    public Mono<GameObject> createEntity(EntityContext meta) {
        return genericCharacterAgentEntityBuilder.createEntity(meta)
                .flatMap(gameObject -> levelCombatDataCharacterInitializer.initialize(gameObject)
                        .then(Mono.just(gameObject)));
    }
}
