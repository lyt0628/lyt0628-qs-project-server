package icu.lyt0628.qs.core.service;

import icu.lyt0628.qs.core.domain.reward.RewardCollection;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

public interface RewardService {
    /**
     * 为当前客户端登录的玩家颁发奖励
     */
    Mono<Void> grantReward(Entity client, RewardCollection rewards);
}
