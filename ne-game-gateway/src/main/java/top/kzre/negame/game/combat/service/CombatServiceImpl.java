package top.kzre.negame.game.combat.service;

import icu.lyt0628.negame.core.combat.*;
import icu.lyt0628.physics.api.math.Vector2Impl;
import icu.lyt0628.qs.constant.Messages;
import top.kzre.negame.world.component.MessagerHolder;
import icu.lyt0628.qs.core.client.ecs.GameSystemManagerComponent;
import top.kzre.negame.world.spawn.EntityManager;
import icu.lyt0628.qs.core.domain.Living;
import icu.lyt0628.qs.core.domain.character.generic.GenericCharacter;
import icu.lyt0628.qs.core.domain.combat.AttackResult;
import icu.lyt0628.qs.core.domain.combat.CombatEffectManagerComponent;
import icu.lyt0628.qs.core.domain.service.combat.CombaterAccessor;
import icu.lyt0628.qs.core.util.messager.DefaultMessager;
import top.kzre.neframework.engine.GameObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;


import java.util.*;

@Slf4j
@Service
public class CombatServiceImpl implements CombatService {
    private final ApplicationContext applicationContext;
    private final CombaterAccessor combaterAccessor;
    private final DamageCalculationDomainService damageCalculationDomainService;

    public CombatServiceImpl(ApplicationContext applicationContext,
                             CombaterAccessor combaterAccessor,
                             DamageCalculationDomainService damageCalculationDomainService) {
        this.applicationContext = applicationContext;
        this.combaterAccessor = combaterAccessor;
        this.damageCalculationDomainService = damageCalculationDomainService;
    }

    @Override
    public Mono<Void> takeHeal(Entity client, String entityId, Heal heal) {
        return Mono.fromRunnable(() -> {
            EntityManager entityMgr = client.requireComponent(EntityManager.class);
            entityMgr.getEntity(entityId)
                    .ifPresentOrElse(gameObject -> {
                        combaterAccessor.takeHeal(gameObject, heal);
                    }, () -> log.warn("CombatService.takeHeal: entity not found {}", entityId));
        });
    }


    @Override
    public Flux<AttackResult> attack(Entity client, String entityId, String[] targetIds, AttackContext context) {
        // 参数空检查（快速失败）
        Objects.requireNonNull(client, "client must not be null");
        Objects.requireNonNull(entityId, "entityId must not be null");
        Objects.requireNonNull(targetIds, "targetIds must not be null");
        Objects.requireNonNull(context, "context must not be null");
        DamageFunc damageFunc = context.damageFunc();
        Objects.requireNonNull(damageFunc, "damageFunc must not be null");

//        client.findComponent(ChannelRequestSenderHolder.class).ifPresentOrElse(holder->{
//            ChannelRequestSender sender = holder.getSender();
//            sender.send(Events.deadEvent(entityId, DeadReason.KILLED, entityId)).subscribe();
//        },()->log.error("no componnt fiond"));

        return Flux.defer(()->{
            EntityManager entityMgr = client.requireComponent(EntityManager.class);
            Optional<GameObject> attackerOpt = entityMgr.getEntity(entityId);

            return attackerOpt.map(attackerGo -> {
                Combater attackerCombater = attackerGo.requireComponent(Combater.class);
                if (attackerCombater == null) {
                    log.warn("Attacker {} missing Combater component", entityId);
                    return Flux.<AttackResult>empty();
                }

                GameSystemManagerComponent systemManager = client.requireComponent(GameSystemManagerComponent.class);
                CombatEffectManagerComponent attackerEffects = systemManager.getOrAddComponent(
                        entityId,
                        CombatEffectManagerComponent.class,
                        () -> applicationContext.getBean(CombatEffectManagerComponent.class)
                );

                List<AttackResult> results = new ArrayList<>();
                Arrays.stream(targetIds).forEach(defenderEntityId -> {
                    entityMgr.getEntity(defenderEntityId).ifPresent(defenderGo -> {
                        if (!defenderGo.containsComponent(Combater.class)) return;

                        Combater defenderCombater = defenderGo.requireComponent(Combater.class);
                        CombatEffectManagerComponent defenderEffects = systemManager.getOrAddComponent(
                                defenderEntityId,
                                CombatEffectManagerComponent.class,
                                () -> applicationContext.getBean(CombatEffectManagerComponent.class)
                        );

                        // 调用领域服务
                        DamageCalculationResult detail = damageCalculationDomainService.applyDamage(
                                attackerCombater, attackerEffects,
                                defenderCombater, defenderEffects,
                                context
                        );

                        // 应用层组装完整 DamageResult
                        AttackResult result = new AttackResult(defenderEntityId, detail.value(), detail.type(),
                                DamageResultStatus.None,detail.isCritical(), entityId, detail.killed());
                        results.add(result);

                        if (defenderGo.containsComponent(GenericCharacter.class)) {
                            defenderGo.requireComponent(GenericCharacter.class)
                                    .hit(Vector2Impl.zero, 1.0f, 0.25f, 0.5f);
                        }

                        checkLivingObject(client, entityId, defenderEntityId, defenderCombater, defenderGo);
                    });
                });

                return Flux.fromIterable(results);
            }).orElseGet(() -> {
                log.warn("Attacker {} not found", entityId);
                return Flux.empty();
            });
        });
    }

    private static void checkLivingObject(Entity client, String entityId, String defenderEntityId,
                                          Combater defenderCombater, GameObject defenderGo) {
        Optional.ofNullable(defenderCombater)
                .map(Combater::getCombatData)
                .filter(combatData -> combatData.health() <= 0)
                .ifPresent(combatData -> {
                    Optional.ofNullable(defenderGo)
                            .filter(go -> go.containsComponent(Living.class))
                            .map(go -> go.requireComponent(Living.class))
                            .ifPresentOrElse(
                                    living -> {
                                        living.die();
                                        // 死亡通知
                                        Optional.ofNullable(client.getOrAddComponent(MessagerHolder.class, ()->new MessagerHolder(new DefaultMessager())))
                                                .ifPresent(messagerHolder ->
                                                        messagerHolder.getMessager().broadcast(Messages.MESSAGE_COMBATER_DIE, defenderEntityId, entityId)
                                                );
                                    },
                                    () -> log.warn("Living component not found on defender {} for death trigger", defenderEntityId)
                            );
                });
    }
}