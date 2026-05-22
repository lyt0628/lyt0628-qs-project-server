package top.kzre.negame.world.spawn;

import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * SpawnTask 的默认实现，用于描述一个待生成的实体。
 */
@Getter
@AllArgsConstructor
public class DefaultSpawnTask implements SpawnTask {
    private String entityId;      // 业务实体唯一标识
    private String entityRid;     // 业务实体配置ID
    private String entityType;    // 实体类型（如 "PLAYER", "MONSTER"）
    private String prefabPath;    // 预制体路径
    private Vector3 position;     // 初始位置
    private Quaternion rotation;  // 初始旋转
}