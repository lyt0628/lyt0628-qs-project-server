package top.kzre.negame.world.prefab.model;


import icu.lyt0628.physics.api.math.Vector3;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class BoxCollider extends Collider {
    private Vector3 halfExtents;

    @Override
    public BehaviourType getType() {
        return BehaviourType.BOX_COLLIDER;
    }
}