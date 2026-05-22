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
public class CapsuleCollider extends Collider {
    private float height;
    private float radius;
    private Vector3 center;

    @Override
    public BehaviourType getType() {
        return BehaviourType.CAPSULE_COLLIDER;
    }
}