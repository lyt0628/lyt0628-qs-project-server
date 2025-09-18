package icu.lyt0628.qs.domain.story;

import icu.lyt0628.qs.common.ecs.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class DefaultStoryPointContext implements StoryPointContext{
    private String id;
    private String eventId;
    private Entity client;
}
