package icu.lyt0628.qs.model.story;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@ToString(callSuper = true)
public class UntilDefeatStoryPoint extends StoryPoint {
    /**
     * 需要被击败的目标实体 id
     */
    private List<String> targetIds = new ArrayList<>();

    @Override
    public StoryPointType getType() {
        return StoryPointType.UNTIL_DEFEAT;
    }
}