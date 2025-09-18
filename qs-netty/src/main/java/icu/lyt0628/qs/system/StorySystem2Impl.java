package icu.lyt0628.qs.system;

import icu.lyt0628.qs.client.spawn.GameEntityManager;
import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.story.PlayerEventState;
import icu.lyt0628.qs.domain.story.StoryEntityExecutorDispatcher;
import icu.lyt0628.qs.domain.story.StoryRuntime;
import icu.lyt0628.qs.domain.util.MoveSyncSender;
import icu.lyt0628.qs.service.EventService;
import icu.lyt0628.qs.util.ClientEntityUtils;
import org.apache.commons.collections4.ListUtils;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Component
public class StorySystem2Impl implements StorySystem2{
    private final EventService eventService;
    private final StoryEntityExecutorDispatcher storyEntityExecutor;

    public StorySystem2Impl(EventService eventService, StoryEntityExecutorDispatcher storyEntityExecutor) {
        this.eventService = eventService;
        this.storyEntityExecutor = storyEntityExecutor;
    }

    @Override
    public Mono<PlayerEventState> getEventState(Entity client, String eventId) {
        StoryRuntime storyRuntime = ClientEntityUtils.getStoryRuntime(client);
        Map<String, PlayerEventState> eventStateMap = storyRuntime.getEventStateMap();
        if (eventStateMap.containsKey(eventId)) {
            return Mono.just(eventStateMap.get(eventId));
        }else {
            return emptyEventState(eventId)
                    .doOnNext(s->eventStateMap.put(s.getEventId(), s));
        }
    }

    /**
     * 现在是两个行动，
     * 取消同步，可取消角色的控制行为，比方说忽略玩家输入和禁用 agnet 控制
     *
     * 先简单禁用同步
     */
    @Override
    public Mono<Void> updateControlEntities(Entity client, String eventId, List<String> entities) {

        return Mono.fromRunnable(()->{
            GameEntityManager entityManager = client.getComponent(GameEntityManager.class);
            getEventState(client, eventId)
                    .doOnNext(eventState->{
                        List<String> controlEntities = eventState.getControlEntities();
                        List<String> addEntities = ListUtils.subtract(entities, controlEntities);

                        for (String entityId : entities) {
                            if(!controlEntities.remove(entityId)){
                                addEntities.add(entityId);
                            }
                        }

                        // 禁用 add 的控制， 这里和客户端同样往外在抽象一层构件
                        for (String entityId : addEntities) {
                            GameObject go = entityManager.getGameObject(entityId);
                            storyEntityExecutor.beginControl(go);
                        }

                        // 启用 remove 的控制
                        for (String entityId : controlEntities) {
                            GameObject go = entityManager.getGameObject(entityId);
                            storyEntityExecutor.endControl(go);
                        }

                        eventState.setControlEntities(entities);
                    });

        });
    }


    private Mono<PlayerEventState> emptyEventState(String eventId) {

        // 查询事件的根故事点
        return eventService.getRootStoryPointIdByEventId(eventId)
                .map(rootSp->{
                    PlayerEventState eventState = new PlayerEventState();
                    eventState.setEventId(eventId);
                    // 故事点完成后才放到 history 中
                    eventState.setCurrent(rootSp);
                    return eventState;
                });
    }


}
