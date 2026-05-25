package icu.lyt0628.qs.model.performance;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EntityAnimationClipPerformance extends Performance {
    /**
     * 进行表演的实体id
     */
    private String entityId;
    /**
     * 表演配置的资源路径
     */
    private String perf;

    @Override
    public PerformanceType getType() {
        return PerformanceType.ENTITY_ANIMATION_CLIP;
    }
}
