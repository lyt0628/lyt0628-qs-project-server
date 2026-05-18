package top.kzre.negame.game.character.entitybuilder;

import icu.lyt0628.qs.engine.GameObject;
import icu.lyt0628.qs.model.constant.EntityTypes;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import top.kzre.negame.game.entity.config.EntityMapping;

@EntityMapping(EntityTypes.PLAYER_CHARACTER)
public class PlayerCharacterLevelCombatDataEntityBuilder implements EntityBuilder{
    private final PlayerCharacterEntityBuilder playerCharacterEntityBuilder;
    private final LevelCombatDataCharacterInitializer levelCombatDataCharacterInitializer;
    public PlayerCharacterLevelCombatDataEntityBuilder(PlayerCharacterEntityBuilder playerCharacterEntityBuilder, LevelCombatDataCharacterInitializer levelCombatDataCharacterInitializer) {
        this.playerCharacterEntityBuilder = playerCharacterEntityBuilder;
        this.levelCombatDataCharacterInitializer = levelCombatDataCharacterInitializer;
    }

    @Override
    public Mono<GameObject> createEntity(EntityContext meta) {
        return playerCharacterEntityBuilder.createEntity(meta)
                .flatMap(gameObject -> levelCombatDataCharacterInitializer.initialize(gameObject)
                        .then(Mono.just(gameObject)));
    }
}
