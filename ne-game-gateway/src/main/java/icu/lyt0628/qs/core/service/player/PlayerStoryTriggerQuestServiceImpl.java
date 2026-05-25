package icu.lyt0628.qs.core.service.player;

import icu.lyt0628.qs.core.service.quest.QuestQueryService;
import icu.lyt0628.qs.model.quest.AcceptableQuest;
import icu.lyt0628.qs.model.quest.AcceptableQuestImplementType;
import icu.lyt0628.qs.model.quest.EventWatchQuest;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

import java.util.Objects;

@Service
public class PlayerStoryTriggerQuestServiceImpl implements PlayerStoryTriggerQuestService {

    private final QuestQueryService questQueryService;
    private final PlayerQuestLifecyclesService playerQuestLifecycleService;

    public PlayerStoryTriggerQuestServiceImpl(QuestQueryService questQueryService, PlayerQuestLifecyclesService playerQuestLifecycleService) {
        this.questQueryService = questQueryService;
        this.playerQuestLifecycleService = playerQuestLifecycleService;
    }

    /**
     * 查询事件监听任务，触发启动的任务
     */
    @Override
    public Mono<Void> onEventStarted(Entity client, String playerId, String eventId) {
        return questQueryService.getAllEventWatchQuests()
                .filter(quest -> Objects.equals(quest.getStartEventId(), eventId))
                .flatMap(quest -> {
                    String questId = quest.getId();
                    return playerQuestLifecycleService.triggerEventQuest(client, playerId, questId);
                })
                .then();
    }

    @Override
    public Mono<Void> onEventCompleted(Entity client, String playerId, String eventId) {
        // 完成的话，还包括 eventQuest和 ChapterQuest 的检查
        return questQueryService.getAllQuests()// TODO 索引方法
                .flatMap(quest -> {
                    String questId = quest.getId();
                    if (quest instanceof EventWatchQuest eventWatchQuest) {
                        if (Objects.equals(eventWatchQuest.getEndEventId(), eventId)) {
                            return playerQuestLifecycleService.completeEventQuest(client, playerId, questId);
                        }
                    } else if (quest instanceof AcceptableQuest acceptableQuest) {
                        if (acceptableQuest.getImplementType() == AcceptableQuestImplementType.EVENT) {
                            if (Objects.equals(acceptableQuest.getRefId(), eventId)) {
                                return playerQuestLifecycleService.completeEventQuest(client, playerId, questId);
                            }

                        }
                    }
                    // 不是符合的任务
                    return Mono.empty();
                })
                .then();
    }


    @Override
    public Mono<Void> onChapterCompleted(Entity client, String playerId, String chapterId) {
        return questQueryService.getAllQuests()// TODO 索引方法
                .flatMap(quest -> {
                    String questId = quest.getId();
                    if (quest instanceof AcceptableQuest acceptableQuest) {
                        if (acceptableQuest.getImplementType() == AcceptableQuestImplementType.EVENT) {
                            if (Objects.equals(acceptableQuest.getRefId(), chapterId)) {
                                return playerQuestLifecycleService.completeEventQuest(client, playerId, questId);
                            }

                        }
                    }

                    return Mono.empty();
                })
                .then();
    }
}