package icu.lyt0628.qs.core.domain.story.story_point.factory;

public interface StoryPointFactoryRegistry {
    void registerByTag(String tag, StoryPointFactory factory);
}
