package icu.lyt0628.qs.domain.story;

import icu.lyt0628.qs.model.math.Transform;
import icu.lyt0628.qs.system.StorySystem2;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * 直到完成某个交互的故事点
 * TODO 客户端通知服务器的交互，交互完毕后再广播客户端交互完成
 */
public class UntilInteractionStoryPoint extends AbstractStoryPoint{


    protected UntilInteractionStoryPoint(Map<String, Transform> initTransform, Map<String, Transform> finalTransform, List<String> controlEntities, StorySystem2 storySystem2) {
        super(initTransform, finalTransform, controlEntities, storySystem2);
    }

    @Override
    public Mono<Boolean> verifyComplete(StoryPointContext context) {
        return null;
    }
}
