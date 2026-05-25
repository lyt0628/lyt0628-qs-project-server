package icu.lyt0628.qs.core.service.player.story;

import icu.lyt0628.qs.model.player.PlayerEventState;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

/**
 * 事件的持久化级别服务
 */
public interface PlayerEventService {

    /**
     * 获取玩家事件的持久化状态（数据库）
     */
    Mono<PlayerEventState> findEventState(String eventId, String playerId);


    /**
     * 完成事件：标记数据库记录为 completed，清除运行时状态。
     * 重入支持
     */
    Mono<Void> completeEvent(Entity client, String eventId);

    /**
     * 检查玩家的该事件是否完成
     */
    Mono<Boolean> isEventCompleted(String playerId, String eventId);

    Mono<Boolean> isEventActive(String playerId, String eventId);

    /**
     * 重置事件（清除运行时状态，删除数据库记录或重置标记）。
     */
    Mono<Void> resetEvent(Entity client, String eventId);
}