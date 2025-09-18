package icu.lyt0628.qs.api.events;

import icu.lyt0628.qs.api.dto.GenericCharacterViewAction;
import icu.lyt0628.qs.api.dto.GenericCharacterViewActionAckDto;
import icu.lyt0628.qs.api.dto.GenericCharacterViewActionEventDto;
import icu.lyt0628.qs.api.event_ack.GameEvent;
import icu.lyt0628.qs.api.event_ack.GameEventMessageConvertor;
import icu.lyt0628.qs.api.util.DtoUtils;
import icu.lyt0628.qs.constant.MessagePaths;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import icu.lyt0628.qs.proto.msg.v1.SC_GenericCharacterViewAction;
import lombok.Getter;
import lombok.RequiredArgsConstructor;


@Getter
@RequiredArgsConstructor
public class GenericCharacterViewActionEvent implements GameEvent<GenericCharacterViewActionEventDto, GenericCharacterViewActionAckDto> {
    private final GenericCharacterViewActionEventDto data;

    private static final GenericCharacterViewEventMessageMessageConvertor convertor = new GenericCharacterViewEventMessageMessageConvertor();


    @Override
    public GameEventMessageConvertor<GenericCharacterViewActionEventDto, GenericCharacterViewActionAckDto> getConvertor() {
        return convertor;
    }


    @Override
    public String getPath() {
        return MessagePaths.SC_GENERIC_CHARACTER_VIEW_ACTION;
    }

    @Override
    public boolean hasResponse() {
        return false;
    }

    private static class GenericCharacterViewEventMessageMessageConvertor implements GameEventMessageConvertor<GenericCharacterViewActionEventDto, GenericCharacterViewActionAckDto>
    {

        @Override
        public GenericCharacterViewActionAckDto convert(GameReq gameReq) {
            return new GenericCharacterViewActionAckDto();
        }

        @Override
        public GameResp.Builder convert(GameResp.Builder builder, GenericCharacterViewActionEventDto domain) {

            SC_GenericCharacterViewAction.Builder payloadBuilder = SC_GenericCharacterViewAction.newBuilder();
            GenericCharacterViewAction action = domain.getAction();
            payloadBuilder
                    .setEntityId(domain.getEntityId())
                    .setAction(DtoUtils.convert(action));
            switch (action) {
                case SET_DEAD -> payloadBuilder.setIsDead(domain.isDead());
                case SET_MOVE_DIRECTION -> payloadBuilder.setMoveDirection(DtoUtils.convert(((GenericCharacterViewActionEventDto) domain).getMoveDirection()));
                case SET_LOCOMOTION_SPEED -> payloadBuilder.setLocomotionSpeed(((GenericCharacterViewActionEventDto) domain).getLocomotionSpeed());
                case null, default -> {
                }
            }

            builder.setScGenericCharacterViewAction(payloadBuilder.build());

            return builder;
        }
    }
}
