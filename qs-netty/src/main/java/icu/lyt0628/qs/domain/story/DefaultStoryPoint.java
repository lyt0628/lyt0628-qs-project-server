package icu.lyt0628.qs.domain.story;

import icu.lyt0628.qs.model.math.Transform;
import icu.lyt0628.qs.system.StorySystem2;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * 一些故事点只具有客户端作用，服务器只需要基本行为，就使用这个默认故事点
 */
public class DefaultStoryPoint extends AbstractStoryPoint{


    protected DefaultStoryPoint(Map<String, Transform> initTransform, Map<String, Transform> finalTransform, List<String> controlEntities, StorySystem2 storySystem2) {
        super(initTransform, finalTransform, controlEntities, storySystem2);
    }

    @Override
    public Mono<Boolean> verifyComplete(StoryPointContext context) {
        return Mono.just(true);
    }
}
