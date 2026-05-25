package top.kzre.negame.game.combat.service;

import icu.lyt0628.negame.core.combat.*;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.qs.core.ClientManager;
import icu.lyt0628.qs.core.client.ecs.GameSystemManagerComponent;
import icu.lyt0628.qs.core.domain.combat.CombatEffectManagerComponent;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import top.kzre.neframework.core.ContextEvent;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.abstraction.combat.AttackEventBus;
import top.kzre.negame.abstraction.combat.CombatEventSource;
import top.kzre.negame.abstraction.combat.event.AttackEvent;
import top.kzre.negame.abstraction.combat.event.DamageEvent;
import top.kzre.negame.abstraction.combat.event.HitEvent;

/**
 * 攻击事件处理器：消费 AttackEvent，执行伤害计算，发布 DamageEvent 与 HitEvent。
 * 同时实现 CombatEventSource，供下游系统（伤害应用、受击表现）订阅。
 */
@Slf4j
@Service
public class AttackEventSubject implements CombatEventSource {

    private final AttackEventBus attackEventBus;
    private final ClientManager entityManager;
    private final DamageCalculationDomainService damageCalculationDomainService;

    private final Sinks.Many<ContextEvent<DamageEvent>> damageSink = Sinks.many().multicast().onBackpressureBuffer();
    private final Sinks.Many<ContextEvent<HitEvent>> hitSink = Sinks.many().multicast().onBackpressureBuffer();

    public AttackEventSubject(AttackEventBus attackEventBus,
                              ClientManager entityManager,
                              DamageCalculationDomainService damageCalculationDomainService) {
        this.attackEventBus = attackEventBus;
        this.entityManager = entityManager;
        this.damageCalculationDomainService = damageCalculationDomainService;
    }

    @PostConstruct
    public void init() {
        attackEventBus.attackEvents()
                .flatMap(this::handleAttackEvent)
                .subscribe(
                        event -> {
                        }, // 结果已在 handleAttackEvent 中处理
                        error -> log.error("Fatal error in attack event stream", error)
                );
    }

    /**
     * 处理单个攻击事件，返回 Flux<DamageEvent> 供外部订阅（此处内部已发布事件）。
     */
    private Flux<DamageEvent> handleAttackEvent(ContextEvent<AttackEvent> contextEvent) {
        Entity client = contextEvent.getContext();
        AttackEvent attack = contextEvent.getEvent();

        return Mono.justOrEmpty(entityManager.findClient(attack.attackerId()))
                .switchIfEmpty(Mono.error(new IllegalStateException("Attacker not found: " + attack.attackerId())))
                .flatMapMany(attacker -> {
                    Combater attackerCombater = attacker.requireComponent(Combater.class);
                    if (attackerCombater == null) {
                        return Flux.error(new IllegalStateException("Attacker missing Combater"));
                    }
                    GameSystemManagerComponent systemManager = client.requireComponent(GameSystemManagerComponent.class);
                    CombatEffectManager attackerEffects = systemManager.getOrAddComponent(
                            attack.attackerId(),
                            CombatEffectManagerComponent.class,
                            CombatEffectManagerComponent::new
                    );
                    return Flux.fromIterable(attack.attackedIds())
                            .flatMap(targetId -> processTarget(client, attack, attackerCombater, attackerEffects,
                                    targetId, attack.attackContext()));
                })
                .onErrorContinue((error, obj) -> log.error("Error processing target in attack event: {}", error.getMessage()));
    }

    /**
     * 处理单个目标，返回该目标的 DamageEvent。
     * 同时发布 HitEvent 到 hitSink。
     */
    private Mono<DamageEvent> processTarget(Entity client, AttackEvent attack, Combater attackerCombater,
                                            CombatEffectManager attackerEffects, String targetId,
                                            AttackContext attackContext) {
        return Mono.justOrEmpty(entityManager.findClient(targetId))
                .filter(defender -> defender.containsComponent(Combater.class))
                .flatMap(defender -> {
                    Combater defenderCombater = defender.requireComponent(Combater.class);
                    GameSystemManagerComponent systemManager = client.requireComponent(GameSystemManagerComponent.class);
                    CombatEffectManagerComponent defenderEffects = systemManager.getOrAddComponent(
                            targetId, CombatEffectManagerComponent.class, CombatEffectManagerComponent::new
                    );

                    DamageCalculationResult detail = damageCalculationDomainService.applyDamage(
                            attackerCombater, attackerEffects, defenderCombater, defenderEffects, attackContext
                    );
                    DamageEvent damageEvent = new DamageEvent(attack.attackerId(), targetId, detail);
                    // 发布 HitEvent
                    HitEvent hitEvent = new HitEvent(attack.attackerId(), targetId, new Vector3(1.0f, 0.25f, 0.5f));
                    hitSink.tryEmitNext(client.eventOf(hitEvent));
                    return Mono.just(damageEvent);
                });
    }


    @Override
    public Flux<ContextEvent<HitEvent>> hitEvents() {
        return hitSink.asFlux();
    }

    @Override
    public Flux<ContextEvent<DamageEvent>> damageEvents() {
        return damageSink.asFlux();
    }
}