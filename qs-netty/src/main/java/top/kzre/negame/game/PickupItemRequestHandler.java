package top.kzre.negame.game;


import com.google.protobuf.InvalidProtocolBufferException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.neframework.envelope.IMessageMapper;
import top.kzre.neframework.envelope.IServerRequestHandler;
import top.kzre.neframework.envelope.RequestContext;
import top.kzre.neframework.envelope.spring.annotation.EnvelopeHandler;

import top.kzre.negame.messages.MessageType;
import top.kzre.negame.messages.msg.player.v1.PickupItemRequest;
import top.kzre.negame.messages.msg.player.v1.PickupItemResponse;

@EnvelopeHandler(messageType = MessageType.CS_PICKUP, mapperClass = PickupItemRequestHandler.class)
public class PickupItemRequestHandler implements IServerRequestHandler<PickupItemRequest, PickupItemResponse>
        , IMessageMapper<PickupItemResponse, PickupItemRequest>{
    @Override
    public Mono<PickupItemResponse> handle(PickupItemRequest request, RequestContext context) {

        return Mono.just(PickupItemResponse.newBuilder()
                        .setSuccess(true)
                .build());
    }
    @Override
    public byte[] serializeOutMessage(PickupItemResponse request) {
        return request.toByteArray();
    }

    @Override
    public PickupItemRequest deserializeInMessage(byte[] body) {
        try {
            return PickupItemRequest.parseFrom(body);
        } catch (InvalidProtocolBufferException e) {
            throw new RuntimeException(e);
        }
    }

}
