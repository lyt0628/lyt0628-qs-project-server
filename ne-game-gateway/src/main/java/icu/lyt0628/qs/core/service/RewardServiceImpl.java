package icu.lyt0628.qs.core.service;

import icu.lyt0628.qs.core.domain.reward.Reward;
import icu.lyt0628.qs.core.domain.reward.RewardCollection;
import icu.lyt0628.qs.core.model.ItemStack;
import icu.lyt0628.qs.core.service.player.PlayerInventoryService;
import icu.lyt0628.qs.model.item.ItemType;
import icu.lyt0628.qs.model.reward.RewardType;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.gateway.util.ClientEntityUtils;

import java.util.List;
import java.util.Optional;

@Service
public class RewardServiceImpl implements RewardService {
    private final PlayerInventoryService playerInventoryService;

    public RewardServiceImpl(PlayerInventoryService playerInventoryService) {
        this.playerInventoryService = playerInventoryService;
    }

    @Override
    public Mono<Void> grantReward(Entity client, RewardCollection rewards) {
        return Flux.fromIterable(rewards.getRewards())
                .groupBy(r -> getRewardGroup(r.type()))
                .flatMap(f -> f.collectList()
                        .flatMap(r -> handleRewardList(r, client)))
                .then();

    }

    RewardGroup getRewardGroup(RewardType type) {
        switch (type) {
            case PROP, WEAPON, EQUIPMENT_MATERIAL, CHARACTER_MATERIAL -> {
                return RewardGroup.INVENTORY;
            }
            case null, default -> {
            }
        }
        return RewardGroup.INVENTORY;
    }

    private Mono<Void> handleRewardList(List<Reward> rewards, Entity client) {
        if (rewards.isEmpty()) {
            return Mono.empty();
        }
        Reward first = rewards.getFirst();
        RewardGroup group = getRewardGroup(first.type());
        return dispatchRewardList(group, rewards, client);
    }

    private Mono<Void> dispatchRewardList(RewardGroup group, List<Reward> rewards, Entity client) {
        if (group == RewardGroup.INVENTORY) {
            return handleInventoryReward(rewards, client);
        } else {
            throw new NotImplementedException();
        }
    }

    private Mono<Void> handleInventoryReward(List<Reward> rewards, Entity client) {
        Optional<String> playerOpt = ClientEntityUtils.findPlayerId(client);
        if (playerOpt.isEmpty()) {
            return Mono.error(new IllegalStateException());
        }
        String playerId = playerOpt.get();
        List<ItemStack> itemStacks = rewards.stream().map(this::rewardToItemPackage).toList();
        return playerInventoryService.addItemPackages(playerId, itemStacks);
    }

    private ItemStack rewardToItemPackage(Reward reward) {
        RewardType rewardType = reward.type();
        if (rewardType == RewardType.WEAPON) {
            return new ItemStack(reward.referenceId(), null, ItemType.WEAPON, reward.amount(), null);
        } else if (rewardType == RewardType.NEW_WEAPON) {
            return new ItemStack(null, reward.referenceId(), ItemType.WEAPON, reward.amount(), null);
        } else {
            throw new NotImplementedException();
        }
    }

    private enum RewardGroup {
        /// 涉及仓库处理的奖励
        INVENTORY
    }
}
