package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.player.PlayerQuestState;
import icu.lyt0628.qs.model.quest.QuestCategory;
import icu.lyt0628.qs.model.quest.QuestState;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PlayerQuestStateRepo extends ReactiveMongoRepository<PlayerQuestState, String> {
    Flux<PlayerQuestState> findAllByPlayerIdAndStateAndType(String playerId, QuestState state, int type);
    Mono<PlayerQuestState> findByPlayerIdAndQuestId(String playerId, String questId);
    Flux<PlayerQuestState> findAllByPlayerId(String playerId);
}
