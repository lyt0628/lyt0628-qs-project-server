package icu.lyt0628.qs.core.service.player.story;

import icu.lyt0628.qs.model.player.PlayerChapterState;
import reactor.core.publisher.Mono;

public interface PlayerChapterService {
    /**
     * 查询玩家的章节进度，如果没有则创建一个空进度
     *
     * @param chapterId 章节ID
     * @param playerId  玩家ID
     * @return 成功则完成
     */
    Mono<PlayerChapterState> getChapterState(String chapterId, String playerId);

    /**
     * 更新章节的当前事件
     */
    Mono<Void> startChapterEvent(String chapterId, String playerId, String eventId);

    Mono<Void> completeChapterEvent(String chapterId, String playerId, String eventId);

    /**
     * 将章节设置为完成
     */
    Mono<Void> completeChapter(String chapterId, String playerId);

    /**
     * 查询章节是否完成
     */
    Mono<Boolean> isChapterCompleted(String playerId, String chapterId);
}
