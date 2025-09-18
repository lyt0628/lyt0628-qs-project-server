package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.story.*;
import reactor.core.publisher.Mono;

/**
 * 事件是最小的内容组织单元，内容就是所谓的实体
 *
 * 主要的责任就是维持事件链表
 *
 * 先把事件简化成单个故事点
 */
public interface EventService {
    Mono<Event> getById(String eventId);

    /**
     * 创建事件的根表演，如果已经存在根表演就把新创建的表演作为 新的根表演，原本的根表演作为其后继
     */
    Mono<Void> createStoryPointAsRoot(String eventId, StoryPointType type);

    /**
     * 创建故事点，并指定它的前驱
     * 创建，删除，以及上下文的查询是 上级资源的责任，修改和宽泛查询是本级资源的责任
     */
    Mono<Void> createStoryPoint(String preId, StoryPointType type);
    Mono<Void> createStoryPointBetween(String preId, String sucId, StoryPointType type);

    /**
     * 删除故事点，只允许删除没有后继的故事点
     */
    Mono<Void> removeStoryPoint(String storyPointId);


    Mono<Event> addSpawnEntity(String eventId, String entityId);
    Mono<Event> addSpawnEntities(String eventId, String[] entityId);
    Mono<Event> removeSpawnEntity(String eventId, String entityId);
    Mono<Event> addDespawnEntity(String eventId, String entityId);
    Mono<Event> removeDespawnEntity(String eventId, String entityId);

}
