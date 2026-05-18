package icu.lyt0628.qs.core.domain.story.story_point.factory;


import icu.lyt0628.qs.core.domain.story.story_point.StoryPoint;
import icu.lyt0628.qs.core.domain.story.story_point.StoryPointModel;

public interface StoryPointFactory {
    StoryPoint getStoryPoint(StoryPointModel model);
}
