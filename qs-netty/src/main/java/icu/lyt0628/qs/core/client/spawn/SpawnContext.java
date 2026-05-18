package icu.lyt0628.qs.core.client.spawn;


import icu.lyt0628.physics.api.math.Vector3;
import top.kzre.neframework.core.Entity;


/**
 * Spawn的状态信息
 */
public interface SpawnContext {
    Entity client();
    /**
     * 关注位置，即玩家的位置
     */
    Vector3 concernPosition();

}
