package top.kzre.negame.world.event;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 世界玩家就绪事件。
 * 在玩家进入世界后，初始生成流程完成时发布，
 * 代表玩家已经可以正常与世界交互（例如实体已创建、客户端已收到初始状态）。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorldPlayerReadyEvent {
    private String playerId;
    private String worldId;
}