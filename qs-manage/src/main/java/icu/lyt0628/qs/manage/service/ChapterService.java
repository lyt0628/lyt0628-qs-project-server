package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.story.Chapter;
import reactor.core.publisher.Mono;

/**
 * 管理的API拥有完整的数据接口
 *
 * 章节管理一个 事件的 DAG
 */
public interface ChapterService {
    Mono<Chapter> getById(String chapterId);

    Mono<Void> createEventAsRoot(String chapterId);

    /**
     * 在给定事件之后创建新的事件
     */
    Mono<Void> createEvent(String preId);
    /**
     * 在相邻的前驱和后继事件之间创建新的事件
     */
    Mono<Void> createEventBetween(String chapterId, String preId, String sucId);


    /**
     * 移除节点。
     * 分成三个情况，
     * 1. 该节点有前驱节点，所有后继节点连接到所有前驱节点
     * 2. 如果该节点是根节点，并且后继节点有一个，后继节点作为根节点
     * 2. 如果该节点是根节点，并且没有后继节点，不进行任何行动
     */
    Mono<Void> removeEvent(String chapterId, String eventId);


    Mono<Chapter> addSpawnEntity(String actId, String entityId);
    Mono<Chapter> addSpawnEntities(String actId, String[] entityId);
    Mono<Chapter> removeSpawnEntity(String actId, String entityId);
    Mono<Chapter> addDespawnEntity(String actId, String entityId);
    Mono<Chapter> removeDespawnEntity(String actId, String entityId);

}