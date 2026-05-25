package top.kzre.negame.world.model;

import icu.lyt0628.physics.api.math.Vector3;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlayerMoveIntent {
    private Vector3 direction;
    private boolean run;
    private boolean jump;
}
