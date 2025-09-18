package icu.lyt0628.qs.api.events;

import icu.lyt0628.qs.api.dto.SpawnAckDto;
import icu.lyt0628.qs.api.dto.SpawnEventDto;
import icu.lyt0628.qs.api.event_ack.GameEvent;
import icu.lyt0628.qs.api.event_ack.GameEventMessageConvertor;
import icu.lyt0628.qs.api.util.DtoUtils;
import icu.lyt0628.qs.constant.MessagePaths;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import icu.lyt0628.qs.proto.msg.v1.SC_SpawnEvent;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

@Getter
public class SpawnEvent implements GameEvent<SpawnEventDto, SpawnAckDto> {
    private final SpawnEventDto data;

    public SpawnEvent(SpawnEventDto data) {
        this.data = data;
    }

    private static final SpawnEventMessageConvertor convertor = new SpawnEventMessageConvertor();

    @Override
    public GameEventMessageConvertor<SpawnEventDto, SpawnAckDto> getConvertor() {
        return convertor;
    }

    @Override
    public String getPath() {
        return MessagePaths.SC_SPAWN_EVENT;
    }

    @Override
    public boolean hasResponse() {
        return true;
    }

    private static class SpawnEventMessageConvertor implements GameEventMessageConvertor<SpawnEventDto, SpawnAckDto>
    {

        @Override
        public SpawnAckDto convert(GameReq gameReq) {
            var entityId = gameReq.getReference();
            SpawnAckDto data = new SpawnAckDto();
            data.setEntityId(entityId);
            return data;
        }

        @Override
        public GameResp.Builder convert(GameResp.Builder builder, SpawnEventDto domain) {
            var dataBuilder = SC_SpawnEvent.newBuilder()
                    .setEntityId(domain.getEntityId())
                    .setTag(domain.getTag())
                    .setPrefab(domain.getPrefab())
                    .setInitEnable(domain.isInitEnable())
                    // TODO Position 和 Rotation 可空
                    .setPosition(DtoUtils.convert(domain.getPosition()))
                    .setRotation(DtoUtils.convert(domain.getRotation()));
            if(StringUtils.isNotBlank(domain.getEntityRid())){
                dataBuilder.setEntiryRid(domain.getEntityRid());
            }

            builder.setScSpawnEvent(dataBuilder.build());
            return builder;
        }
    }
}
