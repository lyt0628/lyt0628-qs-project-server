package icu.lyt0628.qs.model.prefab;

import icu.lyt0628.qs.model.math.Vector3;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 胶囊碰撞体组件的数据
 */
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Data
public class CapsuleCollider extends Collider{
    private float height;
    private float radius;
    private Vector3 center;

    @Override
    public PrefabBehaviourType getType() {
        return PrefabBehaviourType.CAPSULE_COLLIDER;
    }
}
