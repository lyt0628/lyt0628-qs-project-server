package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.player.PlayerDailyQuestState;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PlayerDailyQuestStateRepo extends ReactiveMongoRepository<PlayerDailyQuestState, String> {
    Flux<PlayerDailyQuestState> findAllByPlayerId(String playerId);

    Mono<Void> deleteAllByPlayerId(String playerId);
}
