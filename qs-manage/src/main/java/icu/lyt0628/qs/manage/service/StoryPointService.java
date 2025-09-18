package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.story.PerformanceStoryPoint;
import icu.lyt0628.qs.model.story.StoryPoint;
import icu.lyt0628.qs.model.story.StoryPointType;
import reactor.core.publisher.Mono;


public interface StoryPointService {
    Mono<StoryPoint> getById(String storyPointId);

    /**
     * 将故事点重置为其他类型故事点, 原本故事点的连接数据和spawn配置保留，但是具体表演配置清除
     */
    Mono<StoryPoint> changeStoryPointType(String storyPointId, StoryPointType type);

    ///  具体故事点类型的业务

    Mono<PerformanceStoryPoint> setPerformance(String storyPointId, String performanceId);


    Mono<StoryPoint> addSpawnEntity(String actId, String entityId);
    Mono<StoryPoint> addSpawnEntities(String actId, String[] entityId);
    Mono<StoryPoint> removeSpawnEntity(String actId, String entityId);
    Mono<StoryPoint> addDespawnEntity(String actId, String entityId);
    Mono<StoryPoint> removeDespawnEntity(String actId, String entityId);

}
