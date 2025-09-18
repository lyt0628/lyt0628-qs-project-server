package icu.lyt0628.qs.model.story;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class PersistStoryLayer extends StoryLayer{
    /**
     * 完成该故事层级后，对玩家发放的物品奖励.
     */
    private List<ItemReward> rewards = new ArrayList<>();
}
