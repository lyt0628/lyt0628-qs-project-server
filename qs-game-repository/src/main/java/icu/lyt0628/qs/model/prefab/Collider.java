package icu.lyt0628.qs.model.prefab;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 比本碰撞体数据
 */
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Data
public abstract class Collider extends BehaviourModel {
    /**
     * 碰撞组
     */
    private Integer group;

    /**
     * 碰撞掩码
     */
    private Integer mask;

}
