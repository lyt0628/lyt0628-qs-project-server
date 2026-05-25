package icu.lyt0628.qs.core.domain.util;

import reactor.core.publisher.Mono;

/**
 * 条件类，对玩家以及大世界的信息作出一些判断.
 */
public interface Condition {
    Mono<Boolean> isSatisfied(ConditionContext context);

    ConditionType getType();
}
