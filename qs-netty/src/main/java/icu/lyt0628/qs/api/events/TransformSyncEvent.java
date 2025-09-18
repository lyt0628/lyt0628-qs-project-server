package icu.lyt0628.qs.api.events;

import icu.lyt0628.qs.api.dto.TransformSyncAckDto;
import icu.lyt0628.qs.api.dto.TransformSyncEventDto;
import icu.lyt0628.qs.api.event_ack.GameEvent;
import icu.lyt0628.qs.api.event_ack.GameEventMessageConvertor;
import icu.lyt0628.qs.constant.MessagePaths;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import icu.lyt0628.qs.proto.msg.v1.SC_TransformSync;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class TransformSyncEvent implements GameEvent<TransformSyncEventDto, TransformSyncAckDto> {
    private TransformSyncEventDto data;

    private static final TransformSyncEventMessageConvertor convertor= new TransformSyncEventMessageConvertor();
    @Override
    public GameEventMessageConvertor<TransformSyncEventDto, TransformSyncAckDto> getConvertor() {
        return convertor;
    }

    @Override
    public String getPath() {
        return MessagePaths.SC_TRANSFORM_SYNC;
    }

    @Override
    public boolean hasResponse() {
        return false;
    }

    private static class TransformSyncEventMessageConvertor implements GameEventMessageConvertor<TransformSyncEventDto, TransformSyncAckDto>
    {

        @Override
        public TransformSyncAckDto convert(GameReq gameReq) {
            return new TransformSyncAckDto();
        }

        @Override
        public GameResp.Builder convert(GameResp.Builder builder, TransformSyncEventDto domain) {
            SC_TransformSync.Builder dataBuilder = SC_TransformSync
                    .newBuilder()
                    .setEntityId(domain.getEntityId())
                    .setPosX(domain.getPosX())
                    .setPosY(domain.getPosY())
                    .setPosZ(domain.getPosZ())
                    .setRotX(domain.getRotX())
                    .setRotY(domain.getRotY())
                    .setRotZ(domain.getRotZ())
                    .setRotW(domain.getRotW());

            builder.setScTransformSync(dataBuilder.build());
            return builder;
        }
    }
}
