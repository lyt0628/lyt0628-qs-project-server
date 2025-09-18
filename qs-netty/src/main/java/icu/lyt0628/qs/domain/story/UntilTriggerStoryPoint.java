package icu.lyt0628.qs.domain.story;

import icu.lyt0628.qs.model.math.Transform;
import icu.lyt0628.qs.system.StorySystem2;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;


public class UntilTriggerStoryPoint extends AbstractStoryPoint{


    protected UntilTriggerStoryPoint(Map<String, Transform> initTransform, Map<String, Transform> finalTransform, List<String> controlEntities, StorySystem2 storySystem2) {
        super(initTransform, finalTransform, controlEntities, storySystem2);
    }

    @Override
    public Mono<Boolean> verifyComplete(StoryPointContext context) {
        return null;
    }
}
