package top.kzre.negame.game.character.entitybuilder;

import icu.lyt0628.negame.core.combat.CombatDataModel;
import icu.lyt0628.negame.core.combat.Combater;
import icu.lyt0628.qs.core.domain.character.CharacterInitializer;
import icu.lyt0628.qs.core.domain.character.GameCharacter;
import icu.lyt0628.qs.core.domain.character.Leveling;
import icu.lyt0628.qs.core.domain.combat.CombaterBehaviour;
import icu.lyt0628.qs.core.model.LevelCharacterKey;
import icu.lyt0628.qs.core.service.LevelCombatDataService;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import top.kzre.neframework.engine.GameObject;

import java.util.Optional;

@Component
public class LevelCombatDataCharacterInitializer implements CharacterInitializer {
    private final LevelCombatDataService levelCombatDataService;

    public LevelCombatDataCharacterInitializer(LevelCombatDataService levelCombatDataService) {
        this.levelCombatDataService = levelCombatDataService;
    }

    @Override
    public Mono<Void> initialize(GameObject go) {
        Optional<GameCharacter> characterOptional = go.findComponent(GameCharacter.class);
        if (characterOptional.isEmpty()) {
            return Mono.error(new RuntimeException());
        }
        Optional<Leveling> levelingOptional = go.findComponent(Leveling.class);
        if (levelingOptional.isEmpty()) {
            return Mono.error(new RuntimeException());
        }
        String characterId = characterOptional.get().getCharacterId();
        int level = levelingOptional.get().getLevel();
        LevelCharacterKey levelCharacterKey = new LevelCharacterKey(characterId, level);

        return levelCombatDataService.getCombatData(levelCharacterKey)
                .doOnNext(levelCombatData -> {
                    CombatDataModel snapshot = new CombatDataModel(
                            levelCombatData.getHealth(),
                            levelCombatData.getMana(),
                            levelCombatData.getAttackPower(),
                            levelCombatData.getMagicPower(),
                            levelCombatData.getDefense(),
                            levelCombatData.getMagicDefense(),
                            levelCombatData.getCriticalRate()
                    );


                    Optional<Combater> combaterOptional = go.findComponent(Combater.class);
                    if (combaterOptional.isEmpty()) {
                        CombaterBehaviour combaterBehaviour = new CombaterBehaviour(snapshot);
                        go.addComponent(combaterBehaviour);
                    } else {
                        Combater combater = combaterOptional.get();
                        combater.setBaseCombatData(snapshot);
                    }
                }).then();
    }
}
