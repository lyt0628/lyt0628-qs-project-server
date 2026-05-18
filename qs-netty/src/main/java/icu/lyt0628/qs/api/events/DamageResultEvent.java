package icu.lyt0628.qs.api.events;

import icu.lyt0628.negame.core.combat.DamageResultStatus;
import icu.lyt0628.negame.core.combat.DamageType;
import icu.lyt0628.qs.api.event_ack.GameEvent;
import icu.lyt0628.qs.api.event_ack.GameEventMessageConvertor;
import icu.lyt0628.qs.constant.MessagePaths;
import icu.lyt0628.qs.core.domain.combat.AttackResult;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import lombok.Data;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;


/**
 * 伤害结果事件，用于向客户端推送伤害结算结果。
 */
@Getter
@Slf4j
public class DamageResultEvent implements GameEvent<DamageResultEvent.DamageResultDto, Void> {

    private final DamageResultDto data;

    private static final DamageResultEventMessageConvertor convertor = new DamageResultEventMessageConvertor();

    private DamageResultEvent(DamageResultDto data) {
        this.data = data;
        log.debug("DamageResultEvent created: target={}, value={}, type={}, status={}, crit={}, source={}",
                data.getTargetId(), data.getValue(), data.getType(), data.getStatus(), data.isCritical(), data.getSourceId());
    }

    /**
     * 根据领域对象创建事件实例。
     */
    public static DamageResultEvent create(AttackResult attackResult) {
        DamageResultDto dto = new DamageResultDto();
        dto.setTargetId(attackResult.targetId());
        dto.setValue(attackResult.value());
        dto.setType(attackResult.type());
        dto.setStatus(attackResult.status());
        dto.setCritical(attackResult.isCritical());
        dto.setSourceId(attackResult.sourceId());
        log.debug("Create DamageResultEvent from domain object: target={}, value={}", attackResult.targetId(), attackResult.value());
        return new DamageResultEvent(dto);
    }

    @Override
    public GameEventMessageConvertor<DamageResultDto, Void> getConvertor() {
        return convertor;
    }

    @Override
    public String getPath() {
        return MessagePaths.SC_DAMAGE_RESULT;
    }

    @Override
    public boolean hasResponse() {
        return false;
    }

    // 内部 DTO
    @Data
    public static class DamageResultDto {
        private String targetId;
        private int value;
        private DamageType type;
        private DamageResultStatus status;
        private boolean isCritical;
        private String sourceId;
    }

    // 消息转换器：DTO -> Protobuf
    private static class DamageResultEventMessageConvertor implements GameEventMessageConvertor<DamageResultDto, Void> {

        @Override
        public Void convert(GameReq gameReq) {
            return null;
        }

        @Override
        public GameResp.Builder convert(GameResp.Builder builder, DamageResultDto dto) {
            log.debug("Build GameResp for DamageResult: target={}, value={}, type={}, status={}, crit={}",
                    dto.getTargetId(), dto.getValue(), dto.getType(), dto.getStatus(), dto.isCritical());
            builder.setDamageResult(icu.lyt0628.qs.proto.model.combat.v1.DamageResult.newBuilder()
                    .setTargetId(dto.getTargetId())
                    .setValue(dto.getValue())
                    .setType(toProtoDamageType(dto.getType()))
                    .setStatus(toProtoDamageResultStatus(dto.getStatus()))
                    .setIsCritical(dto.isCritical())
                    .setSourceId(dto.getSourceId() != null ? dto.getSourceId() : "")
                    .build());
            return builder;
        }

        private static icu.lyt0628.qs.proto.model.combat.v1.DamageType toProtoDamageType(DamageType type) {
            var protoType = switch (type) {
                case NORMAL -> icu.lyt0628.qs.proto.model.combat.v1.DamageType.DAMAGE_TYPE_NORMAL;
                case CRITICAL -> icu.lyt0628.qs.proto.model.combat.v1.DamageType.DAMAGE_TYPE_CRITICAL;
                case HEAL -> icu.lyt0628.qs.proto.model.combat.v1.DamageType.DAMAGE_TYPE_HEAL;
                case POISON -> icu.lyt0628.qs.proto.model.combat.v1.DamageType.DAMAGE_TYPE_POISON;
                case TRUE_DAMAGE -> icu.lyt0628.qs.proto.model.combat.v1.DamageType.DAMAGE_TYPE_TRUE_DAMAGE;
            };
            log.trace("Converted DamageType: {} -> {}", type, protoType);
            return protoType;
        }

        private static icu.lyt0628.qs.proto.model.combat.v1.DamageResultStatus toProtoDamageResultStatus(DamageResultStatus status) {
            var protoStatus = switch (status) {
                case None -> icu.lyt0628.qs.proto.model.combat.v1.DamageResultStatus.DAMAGE_RESULT_NONE;
                case Blocked -> icu.lyt0628.qs.proto.model.combat.v1.DamageResultStatus.DAMAGE_RESULT_BLOCKED;
                case Dodged -> icu.lyt0628.qs.proto.model.combat.v1.DamageResultStatus.DAMAGE_RESULT_DODGED;
                case Immune -> icu.lyt0628.qs.proto.model.combat.v1.DamageResultStatus.DAMAGE_RESULT_IMMUNE;
                case Absorb -> icu.lyt0628.qs.proto.model.combat.v1.DamageResultStatus.DAMAGE_RESULT_ABSORB;
            };
            log.trace("Converted DamageResultStatus: {} -> {}", status, protoStatus);
            return protoStatus;
        }
    }
}