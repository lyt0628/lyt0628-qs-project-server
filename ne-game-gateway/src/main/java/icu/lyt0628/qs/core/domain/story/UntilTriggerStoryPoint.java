package icu.lyt0628.qs.core.domain.story;

import icu.lyt0628.qs.core.service.player.story.PlayerEventStateLifecyclesService;
import icu.lyt0628.qs.model.math.Transform;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;


public class UntilTriggerStoryPoint extends AbstractStoryPoint {


    protected UntilTriggerStoryPoint(Map<String, Transform> initTransform, Map<String, Transform> finalTransform, List<String> controlEntities, PlayerEventStateLifecyclesService storySystem2) {
        super(initTransform, finalTransform, controlEntities);
    }

    @Override
    public Mono<Boolean> verifyComplete(StoryPointContext context) {
        return null;
    }
}
