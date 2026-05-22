package top.kzre.negame.gateway.world.component;

import icu.lyt0628.qs.core.ComponentBase;
import lombok.Getter;
import lombok.Setter;

/**
 * 挂载在网关 Entity 上的组件，存储玩家当前所在世界的 ID。
 * 在进入世界成功后设置，离开世界时清除。
 */
@Setter
@Getter
public class WorldHolder extends ComponentBase {
    private String worldId;

    /**
     * 便捷方法：判断玩家是否已进入世界
     */
    public boolean isInWorld() {
        return worldId != null && !worldId.isBlank();
    }
}