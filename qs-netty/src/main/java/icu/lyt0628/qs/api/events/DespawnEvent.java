package icu.lyt0628.qs.api.events;

import icu.lyt0628.qs.api.dto.DespawnAckDto;
import icu.lyt0628.qs.api.dto.DespawnEventDto;
import icu.lyt0628.qs.api.event_ack.GameEvent;
import icu.lyt0628.qs.api.event_ack.GameEventMessageConvertor;
import icu.lyt0628.qs.constant.MessagePaths;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import lombok.Getter;


/**
 * TODO 可以池化
 */
@Getter
public class DespawnEvent implements GameEvent<DespawnEventDto, DespawnAckDto> {
    private final DespawnEventDto data;

    public static GameEvent<DespawnEventDto, DespawnAckDto> create(String entityId){
        DespawnEventDto data = new DespawnEventDto();
        data.setEntityId(entityId);
        return new DespawnEvent(data);
    }

    private DespawnEvent(DespawnEventDto data) {
        this.data = data;
    }

    private static final DespawnEventMessageConvertor convertor = new DespawnEventMessageConvertor();


    @Override
    public GameEventMessageConvertor<DespawnEventDto, DespawnAckDto> getConvertor() {
        return convertor;
    }


    @Override
    public String getPath() {
        return MessagePaths.SC_DESPAWN_EVENT;
    }

    @Override
    public boolean hasResponse() {
        return true;
    }

    private static class DespawnEventMessageConvertor implements GameEventMessageConvertor<DespawnEventDto, DespawnAckDto>
    {

        @Override
        public DespawnAckDto convert(GameReq gameReq) {

            return new DespawnAckDto(gameReq.getReference());
        }


        @Override
        public GameResp.Builder convert(GameResp.Builder builder, DespawnEventDto domain) {
            builder.setReference(domain.getEntityId());
            return builder;
        }
    }
}
