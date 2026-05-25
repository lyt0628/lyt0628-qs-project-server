package icu.lyt0628.qs.core.domain.story.story_point.factory;

import icu.lyt0628.qs.core.ComponentBase;
import icu.lyt0628.qs.core.domain.story.story_point.StoryPoint;
import icu.lyt0628.qs.core.domain.story.story_point.StoryPointModel;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 作为组件提供出去
 */
@Component
public class StoryPointFactoryDispatcher
        extends ComponentBase
        implements StoryPointFactory, StoryPointFactoryRegistry {

    private final ConcurrentHashMap<String, StoryPointFactory> factoryMap = new ConcurrentHashMap<>();
    private final StoryPointFactory defaultFactory = new DefaultStoryPointFactory();

    @Override
    public StoryPoint getStoryPoint(StoryPointModel model) {
        if (factoryMap.containsKey(model.getTag())) {
            StoryPointFactory factory = factoryMap.get(model.getTag());
            return factory.getStoryPoint(model);
        }
        return defaultFactory.getStoryPoint(model);
    }

    @Override
    public void registerByTag(String tag, StoryPointFactory factory) {
        if (Strings.isBlank(tag)) {
            throw new IllegalArgumentException("tag cannot be blank!");
        }
        if (factory == null) {
            throw new IllegalArgumentException("Story Point factory cannot be blank!");
        }

        factoryMap.put(tag, factory);
    }
}
