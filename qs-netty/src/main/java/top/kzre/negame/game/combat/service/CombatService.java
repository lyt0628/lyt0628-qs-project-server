package top.kzre.negame.game.combat.service;

import icu.lyt0628.negame.core.combat.AttackContext;
import icu.lyt0628.negame.core.combat.Heal;
import icu.lyt0628.qs.core.domain.combat.AttackResult;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;


public interface CombatService {

    /**
     * 低级攻击方法。根据攻击者 ID 和目标列表，使用给定的攻击上下文进行伤害计算，
     * 并将所有目标的伤害结果以流的形式返回，供跳字系统、战斗日志等消费。
     *
     * @param attackerId 攻击者实体 ID
     * @param targetIds  目标实体 ID 数组
     * @param context    攻击上下文（技能ID、阶段、倍率等）
     * @return 每个目标产生的 DamageResult 的响应式流（按目标顺序）
     */
    Flux<AttackResult> attack(Entity client, String attackerId, String[] targetIds, AttackContext context);

    /**
     * 直接对目标实体施加治疗（例如药剂、被动回复）。
     */
    Mono<Void> takeHeal(Entity client, String entityId, Heal heal);


}