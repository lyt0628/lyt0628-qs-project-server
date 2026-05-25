package icu.lyt0628.qs.model.performance;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

// TODO 先完成 TimelinePerformance 的表演构建
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UnityTimelinePerformance extends Performance {
    /**
     * TimelineAsset 资源路径
     */
    private String timeline;

    /**
     * 实体对象的绑定，表演前后需要生成和移除实体
     */
    private List<EntityBinding> entityBindings = new ArrayList<>();
    private List<ContextBinding> contextBindings = new ArrayList<>();

    // 其他绑定类型

    @Override
    public PerformanceType getType() {
        return PerformanceType.UNITY_TIMELINE;
    }
}
