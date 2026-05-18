package icu.lyt0628.qs.core.service.quest;

import icu.lyt0628.qs.model.quest.AcceptableQuest;
import icu.lyt0628.qs.model.quest.EventWatchQuest;
import icu.lyt0628.qs.model.quest.Quest;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 任务查询服务，查询任务配置
 */
public interface QuestQueryService {
    /**
     * 获取单个任务配置
     */
    Mono<Quest> getQuest(String questId);

    /**
     * 获取所有任务配置
     */
    Flux<Quest> getAllQuests();

    /**
     * 获取所有事件监听任务
     */
    Flux<EventWatchQuest> getAllEventWatchQuests();

    /**
     * 获取所有可接受任务
     */
    Flux<AcceptableQuest> getAllAcceptableQuests();

    /**
     * 获取可接受任务
     */
    Mono<AcceptableQuest> getAcceptableQuest(String questId);

}