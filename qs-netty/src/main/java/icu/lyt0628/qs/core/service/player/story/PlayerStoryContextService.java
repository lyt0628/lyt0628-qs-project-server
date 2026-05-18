package icu.lyt0628.qs.core.service.player.story;

import icu.lyt0628.qs.model.player.PlayerStoryContext;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 玩家故事进度快照上下文服务
 */
public interface PlayerStoryContextService {

    /**
     * 查询玩家主线进度快照（故事ID固定为 "main"）。
     * 命名约定：get-一定不为空，至少返回默认空进度。
     */
    Mono<PlayerStoryContext> getMainStoryContextByPlayerId(String playerId);

    /**
     * 查询玩家指定故事的进度快照。
     */
    Mono<PlayerStoryContext> getByStoryIdAndPlayerId(String storyId, String playerId);

    /**
     * 保存整个上下文（用于初始化或重置）。
     */
    Mono<PlayerStoryContext> save(PlayerStoryContext context);

    // ========== 幕操作 ==========

    /**
     * 更新当前幕，同时清空章节和事件进度。
     * 语义：进入新幕时调用，将 currentAct 设为新幕ID，actCompleted 设为 false，
     * 并清空 currentChapter、activeChapters、completedChapters。
     */
    Mono<PlayerStoryContext> updateCurrentAct(String storyId, String playerId, String newActId);

    /**
     * 标记当前幕为已完成。
     * 语义：幕完成时调用，将 actCompleted 设为 true，currentAct 保持不变。
     */
    Mono<PlayerStoryContext> markActCompleted(String storyId, String playerId);

    // ========== 章节操作 ==========

    /**
     * 激活一个章节（记录章节内当前激活的事件ID）。
     * 语义：在 activeChapters Map 中添加或更新 chapterId -> eventId 映射，
     */
    Mono<PlayerStoryContext> activateChapter(String storyId, String playerId, String chapterId, String eventId);

    /**
     * 移除章节的激活事件（例如事件完成后清理）。
     * 语义：从 activeChapters 中删除指定 chapterId 的映射。
     */
    Mono<PlayerStoryContext> deactivateChapter(String storyId, String playerId, String chapterId);

    /**
     * 标记章节为已完成。
     * 语义：将 chapterId 加入 completedChapters 集合，并从 activeChapters 中移除，
     * 同时清空 currentChapter。
     */
    Mono<PlayerStoryContext> markChapterCompleted(String storyId, String playerId, String chapterId);

    // ========== 故事操作 ==========

    /**
     * 标记整个故事为已完成。
     * 语义：将 completed 设为 true。
     */
    Mono<PlayerStoryContext> markAsCompleted(String storyId, String playerId);

    Flux<PlayerStoryContext> findAllByPlayerId(String playerId);
}