package top.kzre.negame.world.spawn;

import icu.lyt0628.qs.core.EntityExtendedState;
import icu.lyt0628.qs.core.EntityExtendedStateImpl;
import icu.lyt0628.qs.core.domain.story.PlayerEventState;
import icu.lyt0628.qs.core.misc.ClientEntityExtendedStateKeys;
import icu.lyt0628.qs.core.service.entity.EntityService;
import icu.lyt0628.qs.core.service.player.story.PlayerEventStateQueryService;
import icu.lyt0628.qs.core.service.player.story.PlayerStoryContextService;
import icu.lyt0628.qs.core.service.story.*;
import icu.lyt0628.qs.model.player.PlayerStoryContext;
import icu.lyt0628.qs.model.story.*;
import icu.lyt0628.qs.util.ModelUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.ListUtils;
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
public class StorySpawnSource implements SpawnSource {

    // 依赖注入（保持不变）
    private final GameStoryService storyService;
    private final ActService actService;
    private final ChapterService chapterService;
    private final EventService eventService;
    private final StoryPointService storyPointService;
    private final PlayerStoryContextService playerStoryContextService;
    private final EntityService entityService;
    private final PlayerEventStateQueryService playerEventStateQueryService;

    public StorySpawnSource(GameStoryService storyService,
                            ActService actService,
                            ChapterService chapterService,
                            EventService eventService,
                            StoryPointService storyPointService,
                            PlayerStoryContextService playerStoryContextService,
                            EntityService entityService,
                            PlayerEventStateQueryService playerEventStateQueryService) {
        this.storyService = storyService;
        this.actService = actService;
        this.chapterService = chapterService;
        this.eventService = eventService;
        this.storyPointService = storyPointService;
        this.playerStoryContextService = playerStoryContextService;
        this.entityService = entityService;
        this.playerEventStateQueryService = playerEventStateQueryService;
    }

    // 底层合并两个层级 spawn/despawn
    private static List<String> resolveEntities(List<String> highSpawns,
                                                List<String> lowSpawns,
                                                List<String> lowDespawns) {
        List<String> result = new ArrayList<>(ListUtils.sum(highSpawns, lowSpawns));
        result.removeAll(lowDespawns);
        return result;
    }

    @Override
    public Mono<SpawnResult> query(SpawnContext context) {
        Entity client = context.client();
        EntityExtendedState extendedState = client.getOrAddComponent(EntityExtendedStateImpl.class, EntityExtendedStateImpl::new);
        extendedState.put(ClientEntityExtendedStateKeys.CLIENT_EXTENDED_STATE_KEY_STORY_SPAWN_SOURCE_QUERY_TIME,
                Instant.now().toEpochMilli());
        Optional<String> playerIdOpt = ClientEntityUtils.findPlayerId(client);
        if (playerIdOpt.isEmpty()) {
            return Mono.just(SpawnResult.empty());
        }
        String playerId = playerIdOpt.get();

        return playerStoryContextService.findAllByPlayerId(playerId)
                .filter(ctx -> !ctx.isCompleted())
                .flatMap(ctx -> storyService.getById(ctx.getStoryId())
                        .flatMap(story -> processStory(story, ctx, client)))
                .collectList()
                .map(SpawnUtils::mergeResults)   // 使用工具类合并
                .defaultIfEmpty(new SpawnResult(List.of(), List.of()));
    }

    private Mono<SpawnResult> processStory(GameStory story, PlayerStoryContext ctx, Entity client) {
        String currentAct = ctx.getCurrentAct();
        if (StringUtils.isBlank(currentAct)) {
            if (story.getActIds().isEmpty()) return Mono.empty();
            currentAct = story.getActIds().get(0);
        }
        return handleAct(story, ctx, currentAct, client);
    }

    private Mono<SpawnResult> handleAct(GameStory story, PlayerStoryContext ctx, String actId, Entity client) {
        return actService.getById(actId)
                .flatMapMany(act -> {
                    Map<String, String> activeChapterEvents = ctx.getActiveChapterEvents();
                    return chapterService.getAllByActId(actId)
                            .filter(chapter -> !ctx.getCompletedChapters().contains(chapter.getId()))
                            .flatMap(chapter -> {
                                String chapterId = chapter.getId();
                                String activeEventId = activeChapterEvents.getOrDefault(chapterId,
                                        chapter.getStartEventId());
                                if (StringUtils.isBlank(activeEventId)) return Mono.empty();
                                return eventService.getById(activeEventId)
                                        .flatMap(event -> handleEvent(story, act, chapter, event, client));
                            });
                })
                .collectList()
                .map(SpawnUtils::mergeResults)
                .defaultIfEmpty(new SpawnResult(List.of(), List.of()));
    }

    private Mono<SpawnResult> handleEvent(GameStory story, Act act, Chapter chapter, Event event, Entity client) {
        return playerEventStateQueryService.findEventState(client, event.getId())
                .defaultIfEmpty(new PlayerEventState())
                .flatMap(eventState -> {
                    String currentStoryPoint = eventState.getCurrent();
                    return handleStoryPoint(story, act, chapter, event, currentStoryPoint);
                });
    }

    private Mono<SpawnResult> handleStoryPoint(GameStory story, Act act, Chapter chapter, Event event,
                                               String currentStoryPoint) {
        if (StringUtils.isNotBlank(currentStoryPoint)) {
            return storyPointService.getById(currentStoryPoint)
                    .flatMap(storyPoint -> buildResultForStoryPoint(story, act, chapter, event, storyPoint))
                    .switchIfEmpty(buildResultForStoryPoint(story, act, chapter, event, null));
        } else {
            return buildResultForStoryPoint(story, act, chapter, event, null);
        }
    }

    private Mono<SpawnResult> buildResultForStoryPoint(GameStory story, Act act, Chapter chapter,
                                                       Event event, StoryPoint storyPoint) {
        List<String> spawns = resolveSpawnEntities(story, act, chapter, event, storyPoint);
        Set<String> despawns = collectDespawnEntities(story, act, chapter, event, storyPoint);

        return Flux.fromIterable(spawns)
                .flatMap(rid -> entityService.getById(rid).flatMap(this::toSpawnTask))
                .collectList()
                .map(tasks -> (SpawnResult) new SpawnResult(tasks, new ArrayList<>(despawns)))
                .switchIfEmpty(Mono.just(new SpawnResult(List.of(), new ArrayList<>(despawns))));
    }

    private List<String> resolveSpawnEntities(GameStory story, Act act, Chapter chapter, Event event, StoryPoint storyPoint) {
        List<String> spawns = resolveEntities(story.getSpawnEntities(), act.getSpawnEntities(), act.getDespawnEntities());
        spawns = resolveEntities(spawns, chapter.getSpawnEntities(), chapter.getDespawnEntities());
        spawns = resolveEntities(spawns, event.getSpawnEntities(), event.getDespawnEntities());
        if (storyPoint != null) {
            spawns = resolveEntities(spawns, storyPoint.getSpawnEntities(), storyPoint.getDespawnEntities());
        }
        return spawns;
    }

    private Set<String> collectDespawnEntities(GameStory story, Act act, Chapter chapter, Event event, StoryPoint storyPoint) {
        Set<String> despawns = new HashSet<>(story.getDespawnEntities());
        despawns.addAll(act.getDespawnEntities());
        despawns.addAll(chapter.getDespawnEntities());
        despawns.addAll(event.getDespawnEntities());
        if (storyPoint != null) {
            despawns.addAll(storyPoint.getDespawnEntities());
        }
        return despawns;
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
        EntityExtendedState extendedState = client.getOrAddComponent(EntityExtendedStateImpl.class, EntityExtendedStateImpl::new);
        Long storyUpdateTime = extendedState.get(ClientEntityExtendedStateKeys.CLIENT_EXTENDED_STATE_KEY_STORY_SYSTEM_UPDATE_TIME);
        if (storyUpdateTime == null) return false;
        Long lastQueryTime = extendedState.get(ClientEntityExtendedStateKeys.CLIENT_EXTENDED_STATE_KEY_STORY_SPAWN_SOURCE_QUERY_TIME);
        return lastQueryTime == null || lastQueryTime <= storyUpdateTime;
    }
}