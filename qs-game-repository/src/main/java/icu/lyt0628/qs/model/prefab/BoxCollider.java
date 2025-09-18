package icu.lyt0628.qs.model.prefab;

import icu.lyt0628.qs.model.math.Vector3;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Data
public class BoxCollider extends BehaviourModel{
    private Vector3 halfExtents;

    @Override
    public PrefabBehaviourType getType() {
        return PrefabBehaviourType.BOX_COLLIDER;
    }
}
