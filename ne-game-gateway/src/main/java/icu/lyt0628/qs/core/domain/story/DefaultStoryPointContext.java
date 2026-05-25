package icu.lyt0628.qs.core.domain.story;

import lombok.AllArgsConstructor;
import lombok.Data;
import top.kzre.neframework.core.Entity;

@AllArgsConstructor
@Data
public class DefaultStoryPointContext implements StoryPointContext {
    private String id;
    private String eventId;
    private Entity client;
}
