package icu.lyt0628.qs.core.service.player;

import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

/**
 * 玩家故事任务进度更新服务
 * TODO 泛化成通用监听器
 */
public interface PlayerStoryTriggerQuestService {
    Mono<Void> onEventStarted(Entity client, String playerId, String eventId);

    Mono<Void> onEventCompleted(Entity client, String playerId, String eventId);

    Mono<Void> onChapterCompleted(Entity client, String playerId, String chapterId);
}
