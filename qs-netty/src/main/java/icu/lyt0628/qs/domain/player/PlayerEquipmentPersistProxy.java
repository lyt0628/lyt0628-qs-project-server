package icu.lyt0628.qs.domain.player;

import icu.lyt0628.qs.common.ecs.ComponentBase;

/**
 * Client 级别组件，玩家角色的装备信息根据这里的数据创建和持久化
 *
 */
public class PlayerEquipmentPersistProxy extends ComponentBase {
    /**
     * 代理对象
     */
    private PlayerEquipment target;

    public void initialize(PlayerEquipment target){
        this.target = target;
    }
}
