package icu.lyt0628.qs.core.service.player.story;

import icu.lyt0628.qs.core.domain.story.*;
import icu.lyt0628.qs.core.service.story.EventService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.ListUtils;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.engine.GameObject;
import top.kzre.negame.gateway.util.ClientEntityUtils;
import top.kzre.negame.world.spawn.EntityManager;
import top.kzre.negame.world.spawn.SpawnService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@Slf4j
public class PlayerEventStateLifecyclesServiceImpl implements PlayerEventStateLifecyclesService {
    private final EventService eventService;
    private final StoryEntityExecutorDispatcher storyEntityExecutor;
    private final StoryPointFactory storyPointFactory;

    public PlayerEventStateLifecyclesServiceImpl(EventService eventService, StoryEntityExecutorDispatcher storyEntityExecutor, StoryPointFactory storyPointFactory) {
        this.eventService = eventService;
        this.storyEntityExecutor = storyEntityExecutor;
        this.storyPointFactory = storyPointFactory;

    }

    @Override
    public Mono<Void> startEvent(Entity client, String eventId) {
        return getOrCreateEventState(client, eventId).then();
    }


    private Mono<PlayerEventState> getOrCreateEventState(Entity client, String eventId) {
        StoryRuntime storyRuntime = ClientEntityUtils.getStoryRuntime(client);
        Map<String, PlayerEventState> eventStateMap = storyRuntime.getEventStateMap();
        PlayerEventState existing = eventStateMap.get(eventId);
        if (existing == null) {
            return emptyEventState(eventId)
                    .doOnNext(eventState -> saveEventState(client, eventState));
        } else {
            return Mono.just(existing);
        }
    }


    @Override
    public Mono<Void> startEventStoryPoint(Entity client, String eventId, String storyPointId) {
        return getOrCreateEventState(client, eventId)
                .flatMap(eventState -> {
                    SpawnService spawnService = client.requireComponent(SpawnService.class);
                    eventState.setCurrent(storyPointId);
                    saveEventState(client, eventState);
                    StoryUtils.updateTimestamp(client); // 更新故事脏时间，确保实体正确刷新， TODO 故事点是表演最小单位，其实只需要这里刷新就行了
                    return spawnService.flush() // 先于启动触发了
                            .then(entryStoryPoint(client, eventId, storyPointId));
                }).then();

    }

    @Override
    public Mono<Void> completeEventStoryPoint(Entity client, String eventId, String storyPointId) {
        return getOrCreateEventState(client, eventId)
                .flatMap(eventState -> {
                    SpawnService spawnService = client.requireComponent(SpawnService.class);
                    String current = eventState.getCurrent();
                    assert Objects.equals(current, storyPointId);
                    eventState.getHistory().add(current);
                    saveEventState(client, eventState);
                    return exitStoryPoint(client, eventId, storyPointId)
                            .then(Mono.defer((() -> {
                                StoryUtils.updateTimestamp(client);
                                return spawnService.flush();
                            })));
                }).then();
    }


    /**
     * 构建故事点领域，执行故事点启动行动
     */
    private Mono<Void> entryStoryPoint(Entity client, String eventId, String storyPointId) {
        return buildStoryPointDomain(storyPointId)
                .flatMap(storyPoint -> {
                    log.info("Story point entry: eventId={}, storyPointId={}", eventId, storyPointId);
                    DefaultStoryPointContext context = new DefaultStoryPointContext(storyPointId, eventId, client);
                    return updateControlEntities(client, eventId, storyPoint.getControlEntities())
                            .then(storyPoint.entry(context));
                });
    }

    private Mono<Void> exitStoryPoint(Entity client, String eventId, String storyPointId) {
        return buildStoryPointDomain(storyPointId)
                .flatMap(storyPoint -> {
                    log.info("Story point exit: eventId={}, storyPointId={}", eventId, storyPointId);
                    DefaultStoryPointContext context = new DefaultStoryPointContext(storyPointId, eventId, client);
                    return storyPoint.exit(context);
                });
    }

    private Mono<StoryPoint> buildStoryPointDomain(String storyPointId) {
        return storyPointFactory.getStoryPoint(storyPointId);
    }

    private void saveEventState(Entity client, PlayerEventState eventState) {
        if (eventState == null || eventState.getEventId() == null) {
            throw new IllegalArgumentException("Invalid eventState: eventId must not be null");
        }
        StoryRuntime storyRuntime = ClientEntityUtils.getStoryRuntime(client);
        storyRuntime.getEventStateMap().put(eventState.getEventId(), eventState);
    }

    @Override
    public Mono<PlayerEventState> completeEvent(Entity client, String eventId) {
        return Mono.defer(() -> {
            StoryRuntime storyRuntime = ClientEntityUtils.getStoryRuntime(client);
            return Mono.just(storyRuntime.getEventStateMap().remove(eventId));
        });
    }


    private Mono<Void> updateControlEntities(Entity client, String eventId, List<String> entities) {
        // 先获取事件状态（若不存在则自动创建空状态）
        return getOrCreateEventState(client, eventId)
                .doOnNext(eventState -> {
                    List<String> currentControls = eventState.getControlEntities();
                    List<String> toAdd = ListUtils.subtract(entities, currentControls);
                    List<String> toRemove = ListUtils.subtract(currentControls, entities);

                    EntityManager entityManager = client.requireComponent(EntityManager.class);

                    // 执行控制实体变更（同步操作，但包装在 Mono 中）
                    for (String entityId : toAdd) {
                        GameObject go = entityManager.getEntityx(entityId);
                        storyEntityExecutor.beginControl(go);
                    }
                    for (String entityId : toRemove) {
                        GameObject go = entityManager.getEntityx(entityId);
                        storyEntityExecutor.endControl(go);
                    }

                    // 更新事件状态中的控制实体列表
                    eventState.setControlEntities(new ArrayList<>(entities));
                    // 保存运行时状态（可选，因为 eventState 是引用，无需额外保存，但为了清晰可调用 saveEventState）
                    saveEventState(client, eventState);

                }).then();
    }


    private Mono<PlayerEventState> emptyEventState(String eventId) {
        return eventService.getRootStoryPointIdByEventId(eventId)
                .map(rootSp -> {
                    PlayerEventState eventState = new PlayerEventState();
                    eventState.setEventId(eventId);
                    eventState.setCurrent(rootSp);
                    // history 和 controlEntities 默认为空列表（由构造器初始化）
                    return eventState;
                });
    }
}