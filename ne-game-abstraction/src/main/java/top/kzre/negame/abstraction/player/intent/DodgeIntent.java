package top.kzre.negame.abstraction.player.intent;

import icu.lyt0628.physics.api.math.Vector3;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 闪避/翻滚意图，携带世界空间方向向量。
 * 若方向为零向量，表示未指定方向，由表现层自行决定（如使用角色前方）。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DodgeIntent {
    private Vector3 direction;
}