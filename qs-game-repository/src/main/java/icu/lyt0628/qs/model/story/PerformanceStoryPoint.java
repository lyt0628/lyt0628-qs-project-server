package icu.lyt0628.qs.model.story;


import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;


@EqualsAndHashCode(callSuper = true)
@Data
@ToString(callSuper = true)
public class PerformanceStoryPoint extends StoryPoint {
//    @Deprecated
//    private String perfId;
//
//    /**
//     * 表演树的id，客户端从客户端加载表演
//     */
//    private String perfTreeId;

    @Override
    public StoryPointType getType() {
        return StoryPointType.PERFORMANCE;
    }
}
