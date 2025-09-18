package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.player.PlayerStoryState;
import reactor.core.publisher.Mono;

/**
 * 玩家故事线服务
 * 获取玩家进度的方式是，
 * 遍历所有故事->获取玩家故事层次进度
 */
public interface PlayerStoryStateService {
    /**
     * 获取玩家某一个故事线的进度
     */
    Mono<PlayerStoryState> getStoryState(String storyId, String playerId);
}
