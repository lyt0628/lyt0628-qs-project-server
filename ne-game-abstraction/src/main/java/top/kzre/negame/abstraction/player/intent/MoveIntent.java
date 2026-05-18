package top.kzre.negame.abstraction.player.intent;

import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.math.Vector3Impl;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import top.kzre.neframework.core.Entity;

/**
 * 移动意图，携带世界空间方向向量与奔跑标志。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MoveIntent {
    private Entity client;
    private Vector3Impl direction;
    private boolean isRunning;
}