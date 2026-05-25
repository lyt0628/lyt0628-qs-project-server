package icu.lyt0628.qs.model.performance;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HudPerformance extends Performance {
    /**
     * 视图控制器的容器地址
     */
    private String viewId;

    @Override
    public PerformanceType getType() {
        return PerformanceType.STANDALONE_HUD;
    }
}
