package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.player.PlayerEventState;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface PlayerEventStateRepo extends ReactiveMongoRepository<PlayerEventState, String> {
    Mono<PlayerEventState> findByEventIdAndPlayerId(String eventId, String playerId);
}
