package icu.lyt0628.qs.core.domain.reward;

import icu.lyt0628.qs.model.reward.RewardType;


public record RewardImpl(
        RewardType type,
        int amount,
        String referenceId
) implements Reward {
}
