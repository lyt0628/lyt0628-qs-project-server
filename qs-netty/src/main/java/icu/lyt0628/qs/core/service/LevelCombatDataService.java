package icu.lyt0628.qs.core.service;


import icu.lyt0628.qs.core.model.LevelCharacterKey;
import icu.lyt0628.qs.model.combat.LevelCombatData;
import reactor.core.publisher.Mono;

public interface LevelCombatDataService {
    Mono<LevelCombatData> getCombatData(LevelCharacterKey key);
}
