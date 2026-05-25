package top.kzre.negame.world.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 玩家进入世界事件。
 * 在玩家完成与世界的绑定后发布（world.addPlayer 成功），
 * 代表玩家已成功加入该世界，但尚未完成初始生成。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlayerEnterWorldEvent {
    private String playerId;
    private String worldId;
}