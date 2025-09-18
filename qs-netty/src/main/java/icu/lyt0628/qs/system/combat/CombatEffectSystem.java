package icu.lyt0628.qs.system.combat;

import icu.lyt0628.qs.common.ecs.Entity;
import reactor.core.publisher.Mono;

/**
 * 负责维护组件的 Buff 信息
 * 保证 Buff 被及时添加和移除
 *
 * ECS 也要把握好粒度才行
 *
 * System 要是需要更新周期的话,自己使用 Spring的 定时调度
 */
public interface CombatEffectSystem {
    /**
     * 向实体中添加 Buff，并对其状态进行维持
     */
    Mono<Void> addEffect(Entity client, String targetId);
}
