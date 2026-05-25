package top.kzre.negame.world.spawn;

import icu.lyt0628.qs.core.EntityExtendedState;
import icu.lyt0628.qs.core.misc.ClientEntityExtendedStateKeys;
import icu.lyt0628.qs.core.service.entity.EntityService;
import icu.lyt0628.qs.core.service.player.story.PlayerChapterService;
import icu.lyt0628.qs.core.service.player.story.PlayerEventStateQueryService;
import icu.lyt0628.qs.core.service.story.ChapterService;
import icu.lyt0628.qs.core.service.story.EventService;
import icu.lyt0628.qs.core.service.story.StoryPointService;
import icu.lyt0628.qs.model.quest.AcceptableQuest;
import icu.lyt0628.qs.model.quest.AcceptableQuestImplementType;
import icu.lyt0628.qs.model.quest.QuestState;
import icu.lyt0628.qs.model.quest.QuestTypes;
import icu.lyt0628.qs.model.story.StoryPoint;
import icu.lyt0628.qs.repo.PlayerQuestStateRepo;
import icu.lyt0628.qs.repo.QuestRepo;
import icu.lyt0628.qs.util.ModelUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.gateway.util.ClientEntityUtils;

import java.time.Instant;
import java.util.*;

@Slf4j
@Component
@Scope("prototype")
public class QuestStorySpawnSource implements SpawnSource {

    private final PlayerQuestStateRepo playerQuestStateRepo;
    private final QuestRepo questRepo;
    private final PlayerChapterService playerChapterService;
    private final ChapterService chapterService;
    private final EventService eventService;
    private final PlayerEventStateQueryService playerEventStateQueryService;
    private final StoryPointService storyPointService;
    private final EntityService entityService;

    public QuestStorySpawnSource(PlayerQuestStateRepo playerQuestStateRepo,
                                 QuestRepo questRepo,
                                 PlayerChapterService playerChapterService,
                                 ChapterService chapterService,
                                 EventService eventService,
                                 PlayerEventStateQueryService playerEventStateQueryService,
                                 StoryPointService storyPointService,
                                 EntityService entityService) {
        this.playerQuestStateRepo = playerQuestStateRepo;
        this.questRepo = questRepo;
        this.playerChapterService = playerChapterService;
        this.chapterService = chapterService;
        this.eventService = eventService;
        this.playerEventStateQueryService = playerEventStateQueryService;
        this.storyPointService = storyPointService;
        this.entityService = entityService;
    }

    @Override
    public Mono<SpawnResult> query(SpawnContext context) {
        Entity client = context.client();
        EntityExtendedState extendedState = client.requireComponent(EntityExtendedState.class);
        extendedState.put(ClientEntityExtendedStateKeys.CLIENT_EXTENDED_STATE_KEY_QUEST_SPAWN_SOURCE_QUERY_TIME,
                Instant.now().toEpochMilli());

        Optional<String> playerOpt = ClientEntityUtils.findPlayerId(client);
        if (playerOpt.isEmpty()) {
            return Mono.error(new IllegalStateException());
        }
        String playerId = playerOpt.get();


        // 查询所有活跃的可接取任务，并为每个任务生成一个 SpawnResult，最后合并
        return playerQuestStateRepo.findAllByPlayerIdAndStateAndType(playerId, QuestState.ACTIVE, QuestTypes.ACCEPTABLE)
                .flatMap(questState -> buildSpawnResultForQuest(questState.getQuestId(), client))
                .collectList()
                .map(SpawnUtils::mergeResults)
                .defaultIfEmpty(new SpawnResult(List.of(), List.of()));
    }

    private Mono<SpawnResult> buildSpawnResultForQuest(String questId, Entity client) {
        return questRepo.findById(questId)
                .flatMap(quest -> {
                    if (quest instanceof AcceptableQuest aq) {
                        AcceptableQuestImplementType type = aq.getImplementType();
                        String storyId = aq.getRefId();
                        if (type == AcceptableQuestImplementType.CHAPTER) {
                            return handleChapter(storyId, client);
                        } else if (type == AcceptableQuestImplementType.EVENT) {
                            return handleEventDirectly(storyId, client);
                        }
                    }
                    return Mono.just(new SpawnResult(List.of(), List.of()));
                })
                .defaultIfEmpty(new SpawnResult(List.of(), List.of()));
    }

    // 处理章节类型任务：获取章节，再根据进度找到事件，然后合并生成
    private Mono<SpawnResult> handleChapter(String chapterId, Entity client) {
        Optional<String> playerOpt = ClientEntityUtils.findPlayerId(client);
        if (playerOpt.isEmpty()) {
            return Mono.error(new IllegalStateException());
        }
        String playerId = playerOpt.get();
        return chapterService.getById(chapterId)
                .flatMap(chapter ->
                        playerChapterService.getChapterState(chapterId, playerId)
                                .flatMap(chapterState -> {
                                    String currentEventId = StringUtils.isNotBlank(chapterState.getCurrent())
                                            ? chapterState.getCurrent() : chapter.getStartEventId();
                                    if (StringUtils.isBlank(currentEventId)) {
                                        return Mono.just(new SpawnResult(List.of(), List.of()));
                                    }
                                    return buildSpawnResultForEvent(currentEventId, chapter.getSpawnEntities(), client);
                                })
                )
                .defaultIfEmpty(new SpawnResult(List.of(), List.of()));
    }

    // 处理事件类型任务（无上级章节 spawn）
    private Mono<SpawnResult> handleEventDirectly(String eventId, Entity client) {
        return buildSpawnResultForEvent(eventId, null, client);
    }

    /**
     * 核心：根据事件 ID、上级（章节）的生成实体列表，生成该事件内的 SpawnResult
     */
    private Mono<SpawnResult> buildSpawnResultForEvent(String eventId, List<String> parentSpawns, Entity client) {
        return eventService.getById(eventId)
                .flatMap(event ->
                        playerEventStateQueryService.findEventState(client, eventId)
                                .flatMap(eventState -> {
                                    String spId = eventState.getCurrent();
                                    Mono<StoryPoint> storyPointMono;
                                    if (StringUtils.isNotBlank(spId)) {
                                        storyPointMono = storyPointService.getById(spId);
                                    } else {
                                        storyPointMono = Mono.empty();
                                    }
                                    return storyPointMono
                                            .map(Optional::of)
                                            .defaultIfEmpty(Optional.empty())
                                            .flatMap(optSP -> {
                                                StoryPoint sp = optSP.orElse(null);
                                                // 收集各层 spawn / despawn 并转换为 SpawnTask
                                                // 此处的合并逻辑使用 SpawnUtils，但我们需要先获取实体并转为 SpawnTask
                                                return buildSpawnTasksFromEntities(
                                                        event.getSpawnEntities(), event.getDespawnEntities(),
                                                        sp != null ? sp.getSpawnEntities() : null,
                                                        sp != null ? sp.getDespawnEntities() : null,
                                                        parentSpawns);
                                            });
                                })
                )
                .defaultIfEmpty(new SpawnResult(List.of(), List.of()));
    }

    /**
     * 将各层 entityRid 列表转换为 SpawnTask 列表，并合并
     */
    private Mono<SpawnResult> buildSpawnTasksFromEntities(
            List<String> eventSpawns, List<String> eventDespawns,
            List<String> spSpawns, List<String> spDespawns,
            List<String> parentSpawns) {

        // 收集所有 entityRid -> Mono<SpawnTask>
        List<Mono<SpawnTask>> taskMonos = new ArrayList<>();
        // 父级实体
        if (parentSpawns != null) {
            parentSpawns.forEach(rid -> taskMonos.add(entityService.getById(rid).flatMap(this::toSpawnTask)));
        }
        // 事件实体
        if (eventSpawns != null) {
            eventSpawns.forEach(rid -> taskMonos.add(entityService.getById(rid).flatMap(this::toSpawnTask)));
        }
        // 故事点实体
        if (spSpawns != null) {
            spSpawns.forEach(rid -> taskMonos.add(entityService.getById(rid).flatMap(this::toSpawnTask)));
        }

        // 合并 despawn
        Set<String> allDespawns = new HashSet<>();
        if (eventDespawns != null) allDespawns.addAll(eventDespawns);
        if (spDespawns != null) allDespawns.addAll(spDespawns);
        // 注意：父级 despawn 理论上不应由任务层处理，忽略

        return Flux.merge(taskMonos)
                .collectList()
                .map(tasks -> {
                    // 按层级顺序应用 despawn（先事件 despawn，再故事点 despawn）
                    Map<String, SpawnTask> taskMap = new LinkedHashMap<>();
                    tasks.forEach(t -> taskMap.put(t.getEntityRid(), t));
                    // 先移除事件 despawn
                    if (eventDespawns != null) eventDespawns.forEach(taskMap::remove);
                    // 再移除故事点 despawn
                    if (spDespawns != null) spDespawns.forEach(taskMap::remove);
                    return new SpawnResult(new ArrayList<>(taskMap.values()), new ArrayList<>(allDespawns));
                });
    }

    private Mono<SpawnTask> toSpawnTask(icu.lyt0628.qs.model.entity.Entity entity) {
        return Mono.just(new DefaultSpawnTask(
                entity.getEntityId(),
                entity.getId(),
                entity.getPrefab(),
                ModelUtils.convert(entity.getPosition()),
                ModelUtils.convert(entity.getRotation()),
                entity.getType()));
    }

    @Override
    public boolean isDirty(SpawnContext context) {
        Entity client = context.client();
        EntityExtendedState extendedState = client.requireComponent(EntityExtendedState.class);
        Long questUpdateTime = extendedState.get(ClientEntityExtendedStateKeys.CLIENT_EXTENDED_STATE_KEY_QUEST_SYSTEM_UPDATE_TIME);
        if (questUpdateTime == null) return false;
        Long lastQueryTime = extendedState.get(ClientEntityExtendedStateKeys.CLIENT_EXTENDED_STATE_KEY_QUEST_SPAWN_SOURCE_QUERY_TIME);
        return lastQueryTime == null || lastQueryTime <= questUpdateTime;
    }
}