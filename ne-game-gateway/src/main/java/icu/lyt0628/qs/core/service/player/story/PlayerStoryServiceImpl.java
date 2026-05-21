package icu.lyt0628.qs.core.service.player.story;

import icu.lyt0628.qs.core.domain.story.StoryPointFactory;
import icu.lyt0628.qs.core.service.player.PlayerQuestLifecyclesService;
import icu.lyt0628.qs.core.service.player.PlayerStoryTriggerQuestService;
import icu.lyt0628.qs.core.service.story.ActService;
import icu.lyt0628.qs.core.service.story.ChapterService;
import icu.lyt0628.qs.core.service.story.EventService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.gateway.util.ClientEntityUtils;

import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
public class PlayerStoryServiceImpl implements PlayerStoryLifecyclesService {

    private final PlayerEventStateLifecyclesService eventRuntimeService;
    private final StoryPointFactory storyPointFactory;
    private final PlayerEventService playerEventService;
    private final EventService eventService;
    private final PlayerChapterService playerChapterService;
    private final ChapterService chapterService;
    private final PlayerActService playerActService;
    private final ActService actService;
    private final PlayerQuestLifecyclesService playerQuestLifecyclesService;

    private final PlayerStoryContextService playerStoryContextService;
    private final PlayerStoryTriggerQuestService playerStoryTriggerQuestService;

    public PlayerStoryServiceImpl(StoryPointFactory storyPointFactory,
                                  PlayerEventStateLifecyclesService eventRuntimeService,
                                  PlayerEventService playerEventService,
                                  EventService eventService,
                                  PlayerChapterService playerChapterService,
                                  ChapterService chapterService,
                                  PlayerActService playerActService,
                                  ActService actService,
                                  PlayerQuestLifecyclesService playerQuestLifecyclesService,
                                  PlayerStoryContextService playerStoryContextService, PlayerStoryTriggerQuestService playerStoryTriggerQuestService) {
        this.storyPointFactory = storyPointFactory;
        this.eventRuntimeService = eventRuntimeService;
        this.playerEventService = playerEventService;
        this.eventService = eventService;
        this.playerChapterService = playerChapterService;
        this.chapterService = chapterService;
        this.playerActService = playerActService;
        this.actService = actService;
        this.playerQuestLifecyclesService = playerQuestLifecyclesService;
        this.playerStoryContextService = playerStoryContextService;
        this.playerStoryTriggerQuestService = playerStoryTriggerQuestService;
    }

    // ==================== 故事点 ====================

    /**
     * 启动新的故事点，并刷新世界实体
     */
    @Override
    public Mono<Void> entryStoryPoint(Entity client, String eventId, String storyPointId) {
        Objects.requireNonNull(client, "client must not be null");
        Objects.requireNonNull(eventId, "eventId must not be null");
        Objects.requireNonNull(storyPointId, "storyPointId must not be null");
        return eventRuntimeService.startEventStoryPoint(client, eventId, storyPointId);
    }


    @Override
    public Mono<Void> exitStoryPoint(Entity client, String eventId, String storyPointId) {
        Objects.requireNonNull(client, "client must not be null");
        Objects.requireNonNull(eventId, "eventId must not be null");
        Objects.requireNonNull(storyPointId, "storyPointId must not be null");
        return eventRuntimeService.completeEventStoryPoint(client, eventId, storyPointId);
    }


    // ==================== 事件 ====================

    /**
     * 进入事件，更新章节进度，触发任务
     */
    @Override
    public Mono<Void> entryEvent(Entity client, String chapterId, String eventId) {
        Objects.requireNonNull(client, "client must not be null");
        Objects.requireNonNull(eventId, "eventId must not be null");
        Optional<String> playerOpt = ClientEntityUtils.findPlayerId(client);
        if(playerOpt.isEmpty()){
            return Mono.error(new IllegalStateException()   );
        }
        String playerId = playerOpt.get();
        return eventService.getById(eventId)
                .flatMap(event -> {
                    if (StringUtils.isBlank(chapterId)) {
                        return startQuestEvent(client, eventId, playerId);
                    } else {
                        return startStoryEvent(client, chapterId, eventId, playerId);
                    }
                });
        // 只有故事点级别的刷新是需要立即执行的
//                .then(Mono.fromRunnable(() -> StoryUtils.updateTimestamp(client)));
    }

    private Mono<Void> startStoryEvent(Entity client, String chapterId, String eventId, String playerId) {
        Mono<Void> contextUpdateMono = chapterService.getById(chapterId)
               .flatMap(chapter -> {
                    String storyId = chapter.getStoryId();
                    if (StringUtils.isBlank(storyId)) {
                        log.debug("Chapter {} has no associated story, skipping PlayerStoryContext update", chapterId);
                        return Mono.empty();
                    }
                    return playerStoryContextService.activateChapter(storyId, playerId, chapterId, eventId);
                })
                .then();
        return playerChapterService.startChapterEvent(chapterId, playerId, eventId) // 更新章节
                .then(eventRuntimeService.startEvent(client, eventId)) // 更新运行时事件
                .then(playerStoryTriggerQuestService.onEventStarted(client, playerId, eventId)) // 通知任务系统章节进度
                .then(contextUpdateMono); // 更新故事上下文快照
    }

    private Mono<Void> startQuestEvent(Entity client,String eventId, String playerId) {
        return eventRuntimeService.startEvent(client, eventId)
                .then(playerStoryTriggerQuestService.onEventStarted(client, playerId, eventId));
    }

    /**
     * 退出事件，更新章节进度，触发任务结束
     */
    @Override
    public Mono<Void> exitEvent(Entity client, String chapterId, String eventId) {
        Objects.requireNonNull(client, "client must not be null");
        Objects.requireNonNull(eventId, "eventId must not be null");
        return eventService.getById(eventId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Event not found: " + eventId)))
                .flatMap(event -> {
                    Optional<String> playerOpt = ClientEntityUtils.findPlayerId(client);
                    if(playerOpt.isEmpty()){
                        return Mono.error(new IllegalStateException()   );
                    }
                    String playerId = playerOpt.get();

                    if (StringUtils.isBlank(chapterId)) {
                        return completeQuestEvent(client, eventId, playerId);
                    } else {
                        return completeStoryEvent(client, chapterId, eventId, playerId);
                    }
                })
                .then(Mono.fromRunnable(() -> StoryUtils.updateTimestamp(client)));
    }

    private Mono<Void> completeStoryEvent(Entity client, String chapterId, String eventId, String playerId) {
        Mono<Void> contextUpdateMono = chapterService.getById(chapterId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Chapter not found: " + chapterId)))
                .flatMap(chapter -> {
                    String storyId = chapter.getStoryId();
                    if (StringUtils.isBlank(storyId)) {
                        log.debug("Chapter {} has no associated story, skipping PlayerStoryContext update", chapterId);
                        return Mono.empty();
                    }
                    return playerStoryContextService.deactivateChapter(storyId, playerId, chapterId);
                })
                .then();
        return playerEventService.completeEvent(client, eventId) // runtime 的也由它一并处理的
                .then(playerChapterService.completeChapterEvent(chapterId, playerId, eventId))
                .then(playerStoryTriggerQuestService.onEventCompleted(client,playerId, eventId))
                .then(contextUpdateMono);
    }

    private Mono<Void> completeQuestEvent(Entity client, String eventId, String playerId) {
        return eventRuntimeService.completeEvent(client, eventId)
                .then(playerStoryTriggerQuestService.onEventCompleted(client, playerId, eventId));
    }

    // ==================== 章节 ====================

    @Override
    public Mono<Void> entryChapter(Entity client, String actId, String chapterId) {
        Objects.requireNonNull(client, "client must not be null");
        Objects.requireNonNull(chapterId, "chapterId must not be null");
        Optional<String> playerOpt = ClientEntityUtils.findPlayerId(client);
        if(playerOpt.isEmpty()){
            return Mono.error(new IllegalStateException()   );
        }
        String playerId = playerOpt.get();
        return chapterService.getById(chapterId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Chapter not found: " + chapterId)))
                .flatMap(chapter -> playerChapterService.getChapterState(chapterId, playerId))
                .then(Mono.fromRunnable(() -> StoryUtils.updateTimestamp(client)));
    }

    @Override
    public Mono<Void> exitChapter(Entity client, String actId, String chapterId) {
        Objects.requireNonNull(client, "client must not be null");
        Objects.requireNonNull(chapterId, "chapterId must not be null");
        Optional<String> playerOpt = ClientEntityUtils.findPlayerId(client);
        if(playerOpt.isEmpty()){
            return Mono.error(new IllegalStateException()   );
        }
        String playerId = playerOpt.get();
        return chapterService.getById(chapterId)
                .flatMap(chapter -> {
                    String storyId = chapter.getStoryId();
                    if (StringUtils.isBlank(storyId)) {
                        log.debug("Chapter {} has no associated story, skipping markChapterCompleted", chapterId);
                        return playerChapterService.completeChapter(chapterId, playerId)
                                // 通知任务章节完成
                                .then(playerStoryTriggerQuestService.onChapterCompleted(client, playerId, chapterId));
                    }
                    return playerChapterService.completeChapter(chapterId, playerId)
                            .then(playerStoryContextService.markChapterCompleted(storyId, playerId, chapterId));
                })
                .then(Mono.fromRunnable(() -> StoryUtils.updateTimestamp(client)));
    }

    // ==================== 幕 ====================

    @Override
    public Mono<Void> entryAct(Entity client, String storyId, String actId) {
        Objects.requireNonNull(client, "client must not be null");
        Objects.requireNonNull(storyId, "storyId must not be null");
        Objects.requireNonNull(actId, "actId must not be null");
        Optional<String> playerOpt = ClientEntityUtils.findPlayerId(client);
        if(playerOpt.isEmpty()){
            return Mono.error(new IllegalStateException()   );
        }
        String playerId = playerOpt.get();
        return actService.getById(actId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Act not found: " + actId)))
                .flatMap(act -> playerStoryContextService.updateCurrentAct(storyId, playerId, actId)
                        .then(playerActService.getActState(actId, playerId)))
                .then(Mono.fromRunnable(() -> StoryUtils.updateTimestamp(client)));
    }

    @Override
    public Mono<Void> exitAct(Entity client, String storyId, String actId) {
        Objects.requireNonNull(client, "client must not be null");
        Objects.requireNonNull(storyId, "storyId must not be null");
        Objects.requireNonNull(actId, "actId must not be null");
        Optional<String> playerOpt = ClientEntityUtils.findPlayerId(client);
        if(playerOpt.isEmpty()){
            return Mono.error(new IllegalStateException()   );
        }
        String playerId = playerOpt.get();
        return actService.getById(actId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Act not found: " + actId)))
                .flatMap(act -> playerActService.completeAct(actId, playerId)
                        .then(playerStoryContextService.markActCompleted(storyId, playerId)))
                .then(Mono.fromRunnable(() -> StoryUtils.updateTimestamp(client)));
    }

    // ==================== 故事 ====================

    @Override
    public Mono<Void> entryStory(Entity client, String storyId) {
        Objects.requireNonNull(client, "client must not be null");
        Objects.requireNonNull(storyId, "storyId must not be null");
        Optional<String> playerOpt = ClientEntityUtils.findPlayerId(client);
        if(playerOpt.isEmpty()){
            return Mono.error(new IllegalStateException()   );
        }
        String playerId = playerOpt.get();
        return playerStoryContextService.getByStoryIdAndPlayerId(storyId, playerId)
                .flatMap(playerStoryContextService::save)
                .then(Mono.fromRunnable(() -> StoryUtils.updateTimestamp(client)));
    }

    @Override
    public Mono<Void> exitStory(Entity client, String storyId) {
        Objects.requireNonNull(client, "client must not be null");
        Objects.requireNonNull(storyId, "storyId must not be null");
        Optional<String> playerOpt = ClientEntityUtils.findPlayerId(client);
        if(playerOpt.isEmpty()){
            return Mono.error(new IllegalStateException()   );
        }
        String playerId = playerOpt.get();
        return playerStoryContextService.markAsCompleted(storyId, playerId)
                .then(Mono.fromRunnable(() -> StoryUtils.updateTimestamp(client)));
    }

    // ==================== 辅助方法 ====================



}