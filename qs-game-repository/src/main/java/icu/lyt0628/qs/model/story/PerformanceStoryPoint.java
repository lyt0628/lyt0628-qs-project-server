package icu.lyt0628.qs.model.story;


import lombok.*;

import java.util.ArrayList;
import java.util.List;


@EqualsAndHashCode(callSuper = true)
@Data
@ToString(callSuper = true)
public class PerformanceStoryPoint extends StoryPoint {
    private String perfId;


    @Override
    public StoryPointType getType() {
        return StoryPointType.PERFORMANCE;
    }
}
