package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.player.PlayerStoryContext;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PlayerStoryContextRepo extends ReactiveMongoRepository<PlayerStoryContext, String> {

    Mono<PlayerStoryContext> findByStoryIdAndPlayerId(String storyId, String playerId);

    Flux<PlayerStoryContext> findAllByPlayerId(String playerId);
}
