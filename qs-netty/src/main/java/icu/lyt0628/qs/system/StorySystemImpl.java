package icu.lyt0628.qs.system;

import icu.lyt0628.qs.client.spawn.SpawnService;
import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.domain.story.DefaultStoryPointContext;
import icu.lyt0628.qs.domain.story.StoryPointFactory;
import icu.lyt0628.qs.domain.story.StoryRuntime;
import icu.lyt0628.qs.service.EventService;
import icu.lyt0628.qs.service.PlayerStoryContextService;
import icu.lyt0628.qs.util.ClientEntityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;

/**
 * 武器动作是主要的，服装等其他骨骼应该适应它才行。为此需要额外制作动画.
 * 需要为服装定义类型枚举
 */
@Slf4j
@Service
public class StorySystemImpl implements StorySystem {
    // 凭借服务来更新数据库的故事进度
    private final PlayerStoryContextService playerStoryContextService;
    private final EventService eventService;
    private final StorySystem2 storySystem2;
    private final StoryPointFactory storyPointFactory;

    public StorySystemImpl(PlayerStoryContextService playerStoryContextService, EventService eventService, StoryPointFactory storyPointFactory, StorySystem2 storySystem2) {
        this.playerStoryContextService = playerStoryContextService;
        this.eventService = eventService;
        this.storySystem2 = storySystem2;
        this.storyPointFactory = storyPointFactory;
    }

    @Override
    public long getUpdateTimestamp(Entity client) {
        StoryRuntime runtime = ClientEntityUtils.getStoryRuntime(client);

        return runtime.getUpdateTimestamp();
    }



    /**
     * 校验合法
     * 设置状态
     * 刷新实体
     * 进度行动
     *
     * TODO 对数据合法性进行校验，现在只是完成功能而已
     */
    @Override
    public Mono<Void> entryStoryPoint(Entity client, String eventId,String storyPointId) {

        return storySystem2.getEventState(client, eventId).flatMap(eventState->
        {
            // TODO 加一层 monad 来校验进入
            eventState.setCurrent(storyPointId);
            updateTimestamp(client);

            SpawnService spawnService = client.getComponent(SpawnService.class);
            return spawnService.flush()
                    .then(doEntryStoryPoint(client, eventId, storyPointId));
        });
    }


    /**
     * 退出旧故事点
     */
    private Mono<Void> doExitStoryPoint(Entity client, String eventId, String storyPointId){
        return storyPointFactory.getStoryPoint(storyPointId)
                .flatMap(storyPoint->{
                    log.info("story point exit.eventId={}, id={}.", eventId, storyPointId);
                    DefaultStoryPointContext spContext = new DefaultStoryPointContext(storyPointId, eventId, client);
                    return storyPoint.exit(spContext);
                });
    }

    private Mono<Void> doEntryStoryPoint(Entity client, String eventId, String storyPointId){
        return storyPointFactory.getStoryPoint(storyPointId)
                .flatMap(storyPoint->{
                    log.info("story point entry.eventId={}, id={}.", eventId, storyPointId);
                    DefaultStoryPointContext spContext = new DefaultStoryPointContext(storyPointId, eventId, client);
                    return storyPoint.entry(spContext);
                });
    }

    /**
     * 更新运行时状态更新事件戳
     */
    private static void updateTimestamp(Entity client) {
        ClientEntityUtils.getStoryRuntime(client).setUpdateTimestamp(Instant.now().toEpochMilli());
    }

    @Override
    public Mono<Void> exitStoryPoint(Entity client, String eventId, String storyPointId) {
        return storySystem2.getEventState(client, eventId).flatMap(eventState->
                        doExitStoryPoint(client, eventId, storyPointId)
                                .then(Mono.fromRunnable(()->{
                                    eventState.getHistory().add(storyPointId);
                                    updateTimestamp(client);
                                })));
    }

    @Override
    public Mono<Void> entryEvent(Entity client, String eventId) {
        updateTimestamp(client);
        return Mono.empty();
    }

    @Override
    public Mono<Void> completeEvent(Entity client, String storyPointId) {
        return Mono.empty();
    }

    @Override
    public Mono<Void> entryChapter(Entity client, String chapterId) {
        updateTimestamp(client);
        return Mono.empty();
    }

    @Override
    public Mono<Void> completeChapter(Entity client, String chapterId) {
        return Mono.empty();
    }

    @Override
    public Mono<Void> entryAct(Entity client, String actId) {
        updateTimestamp(client);
        return Mono.empty();
    }

    @Override
    public Mono<Void> completeAct(Entity client, String actId) {
        return Mono.empty();
    }

    @Override
    public Mono<Void> entryStory(Entity client, String storyId) {
        updateTimestamp(client);
        return Mono.empty();
    }

    @Override
    public Mono<Void> completeStory(Entity client, String storyId) {
        return Mono.empty();
    }






}
