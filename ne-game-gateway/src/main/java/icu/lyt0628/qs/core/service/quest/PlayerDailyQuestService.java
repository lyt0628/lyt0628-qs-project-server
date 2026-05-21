package icu.lyt0628.qs.core.service.quest;

import icu.lyt0628.qs.core.model.QuestSnapshot;
import reactor.core.publisher.Flux;

/**
 * 日常任务服务
 */
public interface PlayerDailyQuestService {
    /**
     * 获取当前的日常任务。自动刷新
     */
    Flux<QuestSnapshot> getCurrentDailyQuestSnapshot();
}
