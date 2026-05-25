package icu.lyt0628.qs.model.story;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@EqualsAndHashCode(callSuper = true)
@Data
@ToString(callSuper = true)
public class UntilTriggerStoryPoint extends StoryPoint {
    /**
     * Trigger 的 实体id.
     */
    private String entityId;

    @Override
    public StoryPointType getType() {
        return StoryPointType.UNTIL_TRIGGER;
    }
}
