package icu.lyt0628.qs.model.story;

import icu.lyt0628.qs.model.reward.Reward;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * 持久化故事层，这个层级可以配置一些对用户产生实际效果的属性
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class PersistStoryLayer extends StoryLayer {
    /**
     * 完成该故事层级后，对玩家发放的物品奖励.
     */
    private List<Reward> rewards = new ArrayList<>();
}
