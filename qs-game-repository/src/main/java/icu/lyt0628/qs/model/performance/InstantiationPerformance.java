package icu.lyt0628.qs.model.performance;


import icu.lyt0628.qs.model.math.Quaternion;
import icu.lyt0628.qs.model.math.Vector3;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
public class InstantiationPerformance extends Performance {
    /**
     * VFX 和其他不一样，配置本身和表演是强耦合的
     * 并不是引用其他资源，自己就是完整配置
     * 因此所有数据存在文档中
     * <p>
     * 预制体的资源路径
     */
    private String prefab;
    private String mountPoint;
    private Vector3 pos; // 与表演的属性重复了，所以用缩写
    private Quaternion rot;
    private float duration;
    private boolean autoDestroy;
    private boolean instantiateInWorld;
    private boolean initEnable;

    public InstantiationPerformance() {
        pos = Vector3.zero;
        rot = Quaternion.identity;
    }

    @Override
    public PerformanceType getType() {
        return PerformanceType.INSTANTIATION;
    }
}
