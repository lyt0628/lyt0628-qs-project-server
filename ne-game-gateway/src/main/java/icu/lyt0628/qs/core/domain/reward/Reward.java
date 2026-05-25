package icu.lyt0628.qs.core.domain.reward;

import icu.lyt0628.qs.model.reward.RewardType;

/**
 * 值类型
 */
public interface Reward {
    RewardType type();

    int amount();

    String referenceId();
}
