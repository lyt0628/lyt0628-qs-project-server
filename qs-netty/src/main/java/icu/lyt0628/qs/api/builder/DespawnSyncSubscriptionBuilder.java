package icu.lyt0628.qs.api.builder;

import icu.lyt0628.qs.api.dto.DespawnAckDto;
import icu.lyt0628.qs.api.dto.DespawnSyncDto;
import icu.lyt0628.qs.constant.MessagePaths;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import org.springframework.stereotype.Component;

@Component
public class DespawnSyncSubscriptionBuilder
    extends AbstractSubscriptionBuilder<DespawnAckDto, DespawnSyncDto> {
    @Override
    protected String doBuildPath(String parentPath) {
        return MessagePaths.MESSAGE_DESPAWN;
    }

    @Override
    protected DespawnAckDto extractReq(GameReq domain) {
        String entityId = domain.getReference();

        return new DespawnAckDto(entityId);
    }

    @Override
    protected GameResp.Builder doBuildResp(GameResp.Builder builder, DespawnSyncDto domain) {
        String entityId = domain.entityId();
        builder.setReference(entityId);
        return builder;
    }

}
