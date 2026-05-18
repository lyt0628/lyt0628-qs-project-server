package icu.lyt0628.qs.core.domain.reward;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class RewardCollectionImpl implements RewardCollection{
     private final List<Reward> rewards;

    public RewardCollectionImpl(List<Reward> rewards) {
        this.rewards = rewards;
    }

    @Override
    public Iterable<Reward> getRewards() {
        ArrayList<Reward> result = new ArrayList<>(rewards);
        return rewards;
    }
}
