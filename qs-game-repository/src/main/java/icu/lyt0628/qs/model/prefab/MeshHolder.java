package icu.lyt0628.qs.model.prefab;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 网格数据持有组件，
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class MeshHolder extends BehaviourModel{
    /**
     * 指向网格资源文件的资源id
     */
    private String meshKey;
    /**
     * 模型的名称，用于在模型文件中索引目标模型
     */
    private String modelName;
    /**
     * 是否不加载网格,只加载对象层级,一般用于动画
     * 动画先放一边,我们目前只关注网格,用来做大世界物体的碰撞体
     */
    private boolean nodeOnly;

    @Override
    public PrefabBehaviourType getType() {
        return PrefabBehaviourType.MESH_HOLDER;
    }
}
