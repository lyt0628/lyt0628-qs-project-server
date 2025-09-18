package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.player.PlayerChapterState;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface PlayerChapterStateRepo extends ReactiveMongoRepository<PlayerChapterState, String> {
    Mono<PlayerChapterState> findByChapterIdAndPlayerId(String chapterId, String playerId);

}
