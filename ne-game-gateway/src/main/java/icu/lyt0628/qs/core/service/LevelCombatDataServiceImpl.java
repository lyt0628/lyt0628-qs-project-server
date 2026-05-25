package icu.lyt0628.qs.core.service;

import icu.lyt0628.qs.core.model.LevelCharacterKey;
import icu.lyt0628.qs.model.combat.LevelCombatData;
import icu.lyt0628.qs.repo.LevelCombatDataRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class LevelCombatDataServiceImpl implements LevelCombatDataService {
    private final LevelCombatDataRepo levelCombatDataRepo;

    public LevelCombatDataServiceImpl(LevelCombatDataRepo levelCombatDataRepo) {
        this.levelCombatDataRepo = levelCombatDataRepo;
    }

    @Override
    public Mono<LevelCombatData> getCombatData(LevelCharacterKey key) {
        return levelCombatDataRepo.findByKeyAndLevel(key.characterId(), key.level())
                .switchIfEmpty(Mono.error(new IllegalArgumentException()));
    }
}
