package icu.lyt0628.qs.model.prefab;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 网格数据持有组件，
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class MeshHolder extends BehaviourModel {
    /**
     * 指向网格资源文件的资源id
     */
    private String key;

    /**
     * 是否不加载网格,只加载对象层级,一般用于动画
     * 动画先放一边,我们目前只关注网格,用来做大世界物体的碰撞体
     * 这个应该由配置决定，而不是记录
     */
//    private boolean nodeOnly;
    @Override
    public BehaviourType getType() {
        return BehaviourType.MESH_HOLDER;
    }
}
