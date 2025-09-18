package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.story.Act;
import icu.lyt0628.qs.model.story.Chapter;
import reactor.core.publisher.Mono;

/**
 * 我们的资源工作流是，
 * 先创建空白资源
 * 然后在逐步更新资源
 *
 * 不会一开始就提交完整资源
 */
public interface ActService {
    Mono<Act> getById(String actId);

    /**
     * 为 幕创建新的章节图,以一个新建立的空章节作为根章节，还为根章节创建空事件作为根事件，
     * 根事件没有故事点
     */
    Mono<Void> createChapterGraph(String actId);

    /**
     * 删除章节图，如果要删除章节图，必须保证章节图的根章节没有后继章节
     */
    Mono<Void> removeChapterGraph(String actId,String graphId);

    /**
     * 在给定章节之后创建新的章节.
     */
    Mono<Void> createChapter(String preId);

    /**
     * 在原本的根章节之前创建新的章节作为根章节
     */
    Mono<Void> createChapterAsRoot(String actId, String graphId);

    /**
     * 在指令两个章节之间创建新的章节
     */
    Mono<Void> createChapterBetween(String actId, String preId, String sucId);



    Mono<Act> addSpawnEntity(String actId, String entityId);
    Mono<Act> addSpawnEntities(String actId, String[] entityId);
    Mono<Act> removeSpawnEntity(String actId, String entityId);
    Mono<Act> addDespawnEntity(String actId, String entityId);
    Mono<Act> removeDespawnEntity(String actId, String entityId);

}
