package icu.lyt0628.qs.core.domain.story;

import icu.lyt0628.qs.model.story.ItemReward;

import java.util.List;

public interface PersistLayerContext extends StoryLayerContext {
    List<ItemReward> getRewards();
}
