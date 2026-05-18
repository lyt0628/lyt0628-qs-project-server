package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.player.PlayerCharacter;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface PlayerCharacterRepo extends ReactiveMongoRepository<PlayerCharacter, String> {
    Mono<PlayerCharacter> findByPlayerIdAndCharacterId(String playerId, String characterId);
}
