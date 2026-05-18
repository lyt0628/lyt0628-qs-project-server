package top.kzre.negame.net.combat;

import icu.lyt0628.qs.core.client.ChannelRequestSenderHolder;
import icu.lyt0628.qs.proto.model.combat.v2.DamageResult;
import icu.lyt0628.qs.proto.model.combat.v2.DamageType;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.network.ChannelRequestSender;
import top.kzre.neframework.network.DefaultRequest;
import top.kzre.negame.abstraction.combat.CombatEventSource;
import top.kzre.negame.abstraction.combat.event.DamageEvent;

import java.util.Optional;

@Slf4j
@Service
public class DamageMessageSender {
    public static final String DAMAGE_RESULT_PATH = "character/damage";

    private final CombatEventSource combatEventSource;

    public DamageMessageSender(CombatEventSource combatEventSource) {
        this.combatEventSource = combatEventSource;
    }

    @PostConstruct
    public void init() {
        combatEventSource.damageEvents().subscribe(contextEvent -> {
            // 获取目标实体
            DamageEvent damageEvent = contextEvent.getEvent();
            Entity targetEntity = contextEvent.getContext();

            // 获取网络发送器
            Optional<ChannelRequestSender> senderOpt = Optional.ofNullable(targetEntity.requireComponent(ChannelRequestSenderHolder.class))
                    .map(ChannelRequestSenderHolder::getSender);
            if (senderOpt.isEmpty()) {
                log.warn("No ChannelRequestSender for entity {}", targetEntity.getId());
                return;
            }
            ChannelRequestSender sender = senderOpt.get();

            // 构建 Protobuf 消息并发送
            DefaultRequest<DamageResult> request = new DefaultRequest<>(DAMAGE_RESULT_PATH, false);
            request.setData(buildDamageResult(damageEvent));
            sender.request(request).subscribe(
                    null,
                    err -> log.error("Failed to send damage result for target {}", damageEvent.targetId(), err)
            );
        });
    }

    private DamageResult buildDamageResult(DamageEvent event) {
        DamageResult.Builder builder = DamageResult.newBuilder()
                .setTargetId(event.targetId())
                .setSourceId(event.attackerId())
                .setValue((int) event.detail().value()) // 假设伤害值是浮点数，这里取整
                .setType(toProtoDamageType(event.detail().type()))
                .setIsCritical(event.detail().isCritical())
                // 表现参数可根据需要从 event 中扩充
                .setHitDirX(0)
                .setHitDirY(0)
                .setHitSpeed(1.0f)
                .setImpactTime(0.25f)
                .setStopTime(0.5f)
                .setInterrupt(false);
        return builder.build();
    }

    private DamageType toProtoDamageType(icu.lyt0628.negame.core.combat.DamageType type) {
        return switch (type) {
            case NORMAL -> DamageType.DAMAGE_TYPE_NORMAL;
            case CRITICAL -> DamageType.DAMAGE_TYPE_CRITICAL;
            case HEAL -> DamageType.DAMAGE_TYPE_HEAL;
            case POISON -> DamageType.DAMAGE_TYPE_POISON;
            case TRUE_DAMAGE -> DamageType.DAMAGE_TYPE_TRUE_DAMAGE;
        };
    }
}