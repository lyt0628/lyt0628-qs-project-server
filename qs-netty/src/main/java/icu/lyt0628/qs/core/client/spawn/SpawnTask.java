package icu.lyt0628.qs.core.client.spawn;


import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;

public interface SpawnTask {
    String getEntityId();
    /**
     * 实体的记录id，表示实体的某个快照状态
     */
    String getEntityRid();
    String getPrefabPath();
    // TODO 无论客户端还是服务器的 transofrm 都以实体的为准
    Vector3 getPosition();
    Quaternion getRotation();
    String getEntityType();
}
