package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.player.PlayerChapterState;
import icu.lyt0628.qs.model.player.PlayerEventState;
import reactor.core.publisher.Mono;

/**
 * 玩家故事进度的查询服务
 */
public interface PlayerStoryService {
    /**
     * 获取玩家的当前章节进度
     */
    Mono<PlayerChapterState> getCurrentChapterState(String playerId);

    /**
     * 获取指定章节的进度状态。
     * 这个服务得自己处理缓存，消息队列，保证拿到的数据不是脏的
     */
    Mono<PlayerChapterState> getChapterState(String playerId, String chapterId);

    /**
     * 获取指定事件的进度状态
     */
    Mono<PlayerEventState> getEventState(String playerId, String eventId);
}
