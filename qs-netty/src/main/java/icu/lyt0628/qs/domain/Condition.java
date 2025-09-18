package icu.lyt0628.qs.domain;

import reactor.core.publisher.Mono;

/**
 * 条件类，对玩家以及大世界的信息作出一些判断.
 */
public interface Condition {
    Mono<Boolean> isSatisfied(ConditionContext context);
    ConditionType getType();
}
