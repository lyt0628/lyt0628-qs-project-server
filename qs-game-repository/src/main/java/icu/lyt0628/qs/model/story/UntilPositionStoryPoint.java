package icu.lyt0628.qs.model.story;

import icu.lyt0628.qs.model.math.Vector3;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 玩家与指定坐标的距离小于 distance
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ToString(callSuper = true)
public class UntilPositionStoryPoint extends StoryPoint {
    private Vector3 pos;
    private float distance;

    @Override
    public StoryPointType getType() {
        return StoryPointType.UNTIL_POSITION;
    }
}
