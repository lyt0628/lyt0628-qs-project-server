package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.player.PlayerStoryContext;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface PlayerStoryContextRepo extends ReactiveMongoRepository<PlayerStoryContext, String> {
    Mono<PlayerStoryContext> findByPlayerId(String playerId);
    Mono<PlayerStoryContext> findByStoryIdAndPlayerId(String storyId, String playerId);
}
