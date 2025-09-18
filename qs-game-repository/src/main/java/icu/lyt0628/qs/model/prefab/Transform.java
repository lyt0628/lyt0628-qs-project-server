package icu.lyt0628.qs.model.prefab;

import icu.lyt0628.qs.model.math.Quaternion;
import icu.lyt0628.qs.model.math.Vector3;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 空间变换组件的数据
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Deprecated
public class Transform extends BehaviourModel{
    private Vector3 position;
    private Quaternion rotation;

    private Transform(){

    }

    @Override
    public PrefabBehaviourType getType() {
        return PrefabBehaviourType.TRANSFORM;
    }
}
