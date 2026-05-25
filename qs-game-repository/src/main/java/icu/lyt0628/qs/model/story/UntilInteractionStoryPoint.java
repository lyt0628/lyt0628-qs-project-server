package icu.lyt0628.qs.model.story;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@ToString(callSuper = true)
public class UntilInteractionStoryPoint extends StoryPoint {
    /**
     * 交互id
     */
    private List<String> interactionIds = new ArrayList<>();

    @Override
    public StoryPointType getType() {
        return StoryPointType.UNTIL_INTERACTION;
    }
}
