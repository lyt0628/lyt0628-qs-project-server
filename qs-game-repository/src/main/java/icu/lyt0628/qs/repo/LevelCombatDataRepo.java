package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.combat.LevelCombatData;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface LevelCombatDataRepo extends ReactiveCrudRepository<LevelCombatData, Long> {
    Mono<LevelCombatData> findByKeyAndLevel(String key, int level);
}
