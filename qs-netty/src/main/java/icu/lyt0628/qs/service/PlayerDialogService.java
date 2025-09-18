package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.player.DialogChoice;
import icu.lyt0628.qs.model.player.DialogState;
import reactor.core.publisher.Mono;

/**
 * 玩家的对话历史状态查询服务.
 * 暂且不考虑是否需要完整的对话线性历史。
 */
public interface PlayerDialogService {

    /**
     * 获取某一个对话节点的玩家选择，如果为 Empty,
     * 表示对话节点尚未进行
     * @param playerId 玩家id
     * @param nodeId 对话节点id
     */
    Mono<DialogChoice> getChoice(String playerId, String nodeId);

    /**
     * 获取玩家在某一个对话节点的状态
     * @param playerId 玩家id
     * @param dialogId 对话id
     */
    Mono<DialogState> getDialogState(String playerId, String dialogId);


}
