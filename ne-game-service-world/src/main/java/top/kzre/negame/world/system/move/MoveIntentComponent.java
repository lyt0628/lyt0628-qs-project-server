package top.kzre.negame.world.system.move;

import icu.lyt0628.physics.api.math.Vector3;
import jakarta.annotation.Nullable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import top.kzre.negame.world.ecs.EcsComponent;

/**
 * 玩家移动输入缓存，由网络层写入，由 MoveSystem 消费。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MoveIntentComponent implements EcsComponent {
    private Vector3 direction;
    private boolean jump;
    private boolean run;
    private long timestamp;

    public void update(@Nullable Vector3 direction, boolean jump, boolean run) {
        this.direction = direction;
        this.jump = jump;
        this.run = run;
        this.timestamp = System.nanoTime();
    }
}