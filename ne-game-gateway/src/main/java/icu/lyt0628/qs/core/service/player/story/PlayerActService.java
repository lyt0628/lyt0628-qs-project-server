package icu.lyt0628.qs.core.service.player.story;

import icu.lyt0628.qs.model.player.PlayerActState;
import reactor.core.publisher.Mono;

public interface PlayerActService {
    /**
     * 获取玩家幕进度信息

     */
    Mono<PlayerActState> getActState(String actId, String playerId);

    /**
     * 完成指定幕
     */
    Mono<Void> completeAct(String actId, String playerId);
}
