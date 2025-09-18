package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.player.PlayerActState;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface PlayerActStateRepo extends ReactiveMongoRepository<PlayerActState, String> {
    Mono<PlayerActState> findByActIdAndPlayerId(String actId, String playerId);
}
