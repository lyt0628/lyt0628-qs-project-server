package icu.lyt0628.qs.core.service.player;

import icu.lyt0628.qs.model.math.Transform;
import reactor.core.publisher.Mono;

/**
 * playerState 设计用来储存杂碎的玩家运行时信息
 */
public interface PlayerStateService {
    Mono<Transform> getPlayerTransform(String playerId);
}
