package icu.lyt0628.qs.client.spawn;

import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.domain.entityfactory.EntityFactoryDispatcher;
import icu.lyt0628.qs.model.player.PlayerStoryContext;
import icu.lyt0628.qs.model.story.*;
import icu.lyt0628.qs.model.util.Pair;
import icu.lyt0628.qs.service.*;
import icu.lyt0628.qs.system.StorySystem;
import icu.lyt0628.qs.system.StorySystem2;
import icu.lyt0628.qs.util.ClientEntityUtils;
import icu.lyt0628.qs.util.ModelUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.ListUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 由游戏故事主线控制的 Spawn, 采集故事线的静态信息来产生 Spawn 任务
 * 查找方式和 GC 查找的方式差不多，
 * 先从 根引用来时，
 * 故事的根引用包括 所有的 GameStory 记录，以及涉及到剧情控制的系统，比如任务系统等
 *
 * TODO 把 NPC001 的 spawn 放到 这里来，由数据库配置，在 故事点1 spawn， 故事点2 despawn
 *
 * 现在只有 spawnSource会生成实体， 实体工厂外部还需要有上下文，但不应该是 spawnsource。
 * 应当是spawnservice，
 *
 */
@Slf4j
@Component
@Scope("prototype")
public class StorySpawnSource implements SpawnSource {
    private final GameStoryService storyService;
    private final ActService actService;
    private final ChapterService chapterService;
    private final EventService eventService;
    private final StoryPointService storyPointService;
    private final PlayerStoryContextService playerStoryContextService;
    private final EntityService entityService;
    private final StorySystem storySystem;
    private final StorySystem2 storySystem2;

    public StorySpawnSource(GameStoryService storyService, ActService actService, ChapterService chapterService, EventService eventService, StoryPointService storyPointService, PlayerStoryContextService playerStoryContextService, EntityService entityService, EntityFactoryDispatcher entityFactory, StorySystem storySystem, StorySystem2 storySystem2) {
        this.storyService = storyService;
        this.actService = actService;
        this.chapterService = chapterService;
        this.eventService = eventService;
        this.storyPointService = storyPointService;
        this.playerStoryContextService = playerStoryContextService;
        this.entityService = entityService;
        this.storySystem = storySystem;
        this.storySystem2 = storySystem2;
    }



    /**
     * 最近一次查询的时间戳
     */
    private long lastQueryTimestamp;


    // TODO 依赖使用 initialize 注入

    @Override
    public Flux<SpawnTask> query(SpawnContext context) {
        updateQueryTimestamp();

        // 先获取依赖
        Entity client = context.client();

        var playerId = ClientEntityUtils.getPlayerId(client);
        if(playerId == null){ // 如果玩家没登录或者其他什么过渡情况，我们认为大世界没有任何实体
            return Flux.empty();
        }
        // TODO 上面这些依赖，直接放到 Context 中

        // 处理故事
        return storyService.getAllStories()
                .flatMap(story->{
                    // 故事进度
                    return playerStoryContextService.getByStoryIdAndPlayerId(story.getId(), playerId)
                            .flatMapMany(storyContext->{
                                String currentAct = storyContext.getCurrentAct();
                                if(StringUtils.isBlank(currentAct)){ // 默认执行第一幕
                                    if(story.getActIds().isEmpty()){ // 没有幕的故事，直接返回空流
                                        return Mono.empty();
                                    }
                                    currentAct = story.getActIds().getFirst();
                                }
                                // 幕
                                return handleAct(story, storyContext, currentAct, client);
                            });
                });
    }

    private Flux<SpawnTask> handleAct(GameStory story, PlayerStoryContext storyContext, String actId, Entity client) {
        return actService.getById(actId)
                .flatMapMany(act -> {
                    Map<String, String> chapterMap = act.getChapterMap();

                    // 用当前进入覆盖原始进度
                    Map<String, String> activeChapters = storyContext.getActiveChapters();
                    chapterMap.putAll(activeChapters);

                    // 章节图
                    return Flux.fromIterable(chapterMap.entrySet())
                            .flatMap(pair -> {
                                String graphId = pair.getKey();
                                String chapterId = pair.getValue();
                                if (StringUtils.isBlank(graphId) || StringUtils.isBlank(chapterId)) {
                                    return Mono.empty();
                                }
                                // 章节
                                return chapterService.getById(chapterId)
                                        // 事件
                                        .flatMapMany(chapter -> eventService.getById(chapter.getRootEventId())
                                                .flatMapMany(event ->handleEvent2(story, act, chapter, event, client)));
                            });
                });
    }

    private void updateQueryTimestamp() {
        lastQueryTimestamp = Instant.now().toEpochMilli();
    }


    private Flux<SpawnTask> handleEvent2(GameStory story, Act act, Chapter chapter, Event event, Entity client){
        return storySystem2.getEventState(client, event.getId())
                .flatMapMany(eventState -> {
                    // 查找最新的故事点
                    String currentStoryPoint = eventState.getCurrent();
                    return handleStoryPoint(story, act, chapter, event, currentStoryPoint);
                });
    }


    private Flux<SpawnTask> handleStoryPoint(GameStory story, Act act, Chapter chapter, Event event, String currentStoryPoint) {
        return storyPointService.getById(currentStoryPoint)
                .flatMapMany(storyPoint -> {

                    List<String> spawns = resolveSpawnEntities(story, act, chapter, event, storyPoint);

                    return Flux.fromIterable(spawns)
                            .flatMap(entityRid -> // 实体已经 构建过了
                                    entityService.getById(entityRid)
                                    .flatMap(this::handleSpawnEntity));
                });
    }
    // TODO 考虑Despawn，这个despawn 是仅仅考虑客户端还是连同服务器，当然是后者，
    // 那么，我们就得自行请求故事点中spawn的实体了. 必须得和前面比对才行. 答案是服务器实体必须自己做自己的请求
    // 通过spawn 的生命周期回调。实体决定自己的死亡时间的死亡操作
    // TODO 添加其他故事点形式
    // 如果要覆盖父结果的配置，首先要先把 父结构的rid 设置到 despawn 中， 再添加自己的 spawn 的新 rid
    // TODO 移除 dirty，所谓的 dirty 就是 rid 与原本的不一样
    private Mono<SpawnTask> handleSpawnEntity(icu.lyt0628.qs.model.entity.Entity entity) {
        return Mono.just(new DefaultSpawnTask(entity.getEntityId(), entity.getId(), entity.getPrefab(), ModelUtils.convert(entity.getPosition()), ModelUtils.convert(entity.getRotation()), entity.getType()));
    }

    private static String findCurrentNode(String root, HashMap<String, String> edgeMap) {
        String currentEvent = root;
        while (edgeMap.get(currentEvent) != null){
            currentEvent = edgeMap.get(currentEvent);
        }
        return currentEvent;
    }

    private static List<String> resolveSpawnEntities(GameStory story, Act act, Chapter chapter, Event event, StoryPoint storyPoint) {
        List<String> spawns = resolveEntities(story.getSpawnEntities(), act.getSpawnEntities(), act.getDespawnEntities());
        spawns = resolveEntities(spawns, chapter.getSpawnEntities(), chapter.getDespawnEntities());
        spawns = resolveEntities(spawns, event.getSpawnEntities(), event.getDespawnEntities());
        spawns = resolveEntities(spawns, storyPoint.getSpawnEntities(), storyPoint.getDespawnEntities());

        log.info("Story={}, Act={}, Chapter={}, Event={}. StoryPoint={}, spawnEntities={}", story.getId(), act.getId(), chapter.getId(), event.getId(), storyPoint.getId(), StringUtils.join(spawns, ','));

        return spawns;
    }

    @Override
    public boolean isDirty(SpawnContext context) {
        // TODO 根据 StorySystem 的更新时间戳 和 自己记录的查询事件戳来获取是否dirty的信息
        return lastQueryTimestamp <= storySystem.getUpdateTimestamp(context.client());
    }

    private static HashMap<String, String> pair2HashMap(List<Pair<String, String>> history ) {

        HashMap<String, String> eventEdgeMap = new HashMap<>();
        for (Pair<String, String> pair : history) {
            eventEdgeMap.put(pair.getFirst(), pair.getSecond());
        }
        return eventEdgeMap;
    }


    /**
     * despawn 的优先级大于spawn，本级的spawn和上级的spawn 都会被消除掉
     */
    private static List<String> resolveEntities(List<String> highSpawns,
                                         List<String> lowSpawns, List<String> lowDespawns){
        List<String> result = ListUtils.sum(highSpawns, lowSpawns);
        result.removeAll(lowDespawns);
        return result;
    }
}
