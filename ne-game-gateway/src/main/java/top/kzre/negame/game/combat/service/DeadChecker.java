package top.kzre.negame.game.combat.service;

import icu.lyt0628.negame.core.character.DeadReason;
import icu.lyt0628.negame.core.combat.Combater;
import icu.lyt0628.qs.core.ClientManager;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.ContextEvent;
import top.kzre.negame.abstraction.character.DeadEventBus;
import top.kzre.negame.abstraction.character.event.DeadEvent;
import top.kzre.negame.abstraction.combat.CombatEventSource;
import top.kzre.negame.abstraction.combat.event.DamageEvent;


@Slf4j
@Service
public class DeadChecker {

    private final CombatEventSource combatEventSource;
    private final DeadEventBus deadEventBus;
    private final ClientManager clientManager;

    public DeadChecker(CombatEventSource combatEventSource,
                       DeadEventBus deadEventBus,
                       ClientManager clientManager) {
        this.combatEventSource = combatEventSource;
        this.deadEventBus = deadEventBus;
        this.clientManager = clientManager;
    }

    @PostConstruct
    public void init() {
        combatEventSource.damageEvents()
                .flatMap(this::checkDeath)
                .subscribe(
                        deadEventBus::push,
                        error -> log.error("Fatal error in DeadChecker pipeline", error)
                );
    }

    /**
     * 检查单个伤害事件对应的目标是否死亡，若是则构建携带目标实体上下文的死亡事件。
     *
     * @param contextEvent 伤害事件
     * @return 可能包含死亡事件的 Mono（若未死亡则为空 Mono）
     */
    private Mono<ContextEvent<DeadEvent>> checkDeath(ContextEvent<DamageEvent> contextEvent) {
        DamageEvent damageEvent = contextEvent.getEvent();
        String targetId = damageEvent.targetId();
        return Mono.justOrEmpty(clientManager.findClient(targetId))
                .filter(target -> {
                    Combater combater = target.requireComponent(Combater.class);
                    if (combater != null && combater.getCombatData() != null) {
                        return combater.getCombatData().health() <= 0;
                    }
                    // 回退到伤害详情的致死标记
                    return damageEvent.detail().killed();
                })
                .map(target -> {
                    DeadEvent deadEvent = new DeadEvent(targetId, damageEvent.attackerId(), DeadReason.KILLED);
                    return target.eventOf(deadEvent);
                });
    }
}