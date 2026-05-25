package icu.lyt0628.qs.model.performance;


import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class QueueAnimationClipPerformance extends Performance {
    /**
     * 动画片段的资源路径
     */
    private String clip;

    private List<AnimationTransition> transitions = new ArrayList<>();

    @Override
    public PerformanceType getType() {
        return PerformanceType.QUEUE_ANIMATION_CLIP;
    }
}
