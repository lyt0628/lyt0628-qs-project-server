package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.player.PlayerStoryState;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface PlayerStoryStateRepo extends ReactiveMongoRepository<PlayerStoryState, String> {
    Mono<PlayerStoryState> findByStoryIdAndPlayerId(String storyId, String playerId);

}
