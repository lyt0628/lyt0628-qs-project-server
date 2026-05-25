package top.kzre.negame.world.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 玩家离开世界事件。
 * 在玩家从世界中移除时发布（例如主动离开、断线、世界销毁等），
 * 用于清理玩家在世界内的相关状态。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlayerLeaveWorldEvent {
    private String playerId;
    private String worldId;
}