package icu.lyt0628.qs.core.service.player;

import icu.lyt0628.qs.model.player.PlayerQuestState;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

public interface PlayerQuestLifecyclesService {

    Mono<PlayerQuestState> acceptQuest(String playerId, String questId);

    Mono<PlayerQuestState> claimReward(Entity client, String playerId, String questId);

    Mono<PlayerQuestState> abandonQuest(String playerId, String questId);

    //    Mono<PlayerQuestState> traceQuest(Entity playerId, String questId);
    Mono<PlayerQuestState> untraceQuest(String playerId, String questId);


    Mono<Void> updateQuestProgress(Entity client, String playerId, String questId, String objectiveId, int delta);

    Mono<PlayerQuestState> triggerEventQuest(Entity client, String playerId, String questId);

    Mono<Void> completeEventQuest(Entity client, String playerId, String questId);
}