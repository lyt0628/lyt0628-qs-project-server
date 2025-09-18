package icu.lyt0628.qs.model.performance;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnimationTransition {
    /**
     * 过度目标动画表演 id
     */
    private String target;

    private boolean waitForExit;
    private Float exitTime;
    private Float duration;
    private Float targetOffset;
}
