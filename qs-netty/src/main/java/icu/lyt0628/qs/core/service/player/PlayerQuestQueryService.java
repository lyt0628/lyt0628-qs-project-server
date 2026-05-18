package icu.lyt0628.qs.core.service.player;

import icu.lyt0628.qs.core.model.QuestSnapshot;
import icu.lyt0628.qs.model.player.PlayerQuestState;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 负责玩家任务进度查询
 */
public interface PlayerQuestQueryService {
    // 查询快照

    /**
     * 获取玩家指定任务的任务快照。
     */
    Mono<QuestSnapshot> getPlayerQuestSnapshot(String playerId, String questId);

    /**
     * 获取玩家所有应该展示的任务快照。经过了规则过滤
     */
    Flux<QuestSnapshot> getAllPlayerQuestSnapshots(String playerId);


    // 查询状态
    Mono<PlayerQuestState> getPlayerQuestState(String playerId, String questId);

    /**
     * 获取所有的任务状态，获取时，会自动把应该创建的任务状态创建了。
     */
    Flux<PlayerQuestState> getAllPlayerQuestStates(String playerId);

    Flux<PlayerQuestState> getAllVisiblePlayerQuestStates(String playerId);


}
