package icu.lyt0628.qs.core.domain.story.story_point.factory;


import icu.lyt0628.qs.core.domain.story.story_point.DefaultStoryPoint;
import icu.lyt0628.qs.core.domain.story.story_point.StoryPoint;
import icu.lyt0628.qs.core.domain.story.story_point.StoryPointModel;

/**
 * 因为只希望 Dispatcher 被绑定到上下文，所以就不标记为组件
 */
public class DefaultStoryPointFactory implements StoryPointFactory {


    public DefaultStoryPointFactory() {

    }

    @Override
    public StoryPoint getStoryPoint(StoryPointModel model) {
        return new DefaultStoryPoint(model);
    }
}
