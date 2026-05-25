package top.kzre.negame.gateway.world.handler;

import com.google.protobuf.InvalidProtocolBufferException;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.envelope.IMessageMapper;
import top.kzre.neframework.envelope.IServerRequestHandler;
import top.kzre.neframework.envelope.RequestContext;
import top.kzre.neframework.envelope.Session;
import top.kzre.neframework.envelope.spring.annotation.EnvelopeHandler;
import top.kzre.negame.constant.SessionAttrKeys;
import top.kzre.negame.gateway.util.SimpleOutBoundProtoMessageMapper;
import top.kzre.negame.gateway.world.service.WorldService;
import top.kzre.negame.messages.MessageType;
import top.kzre.negame.messages.msg.world.v1.EnterWorldRequest;
import top.kzre.negame.messages.msg.world.v1.EnterWorldResponse;

import java.util.Optional;

/**
 * 进入游戏世界的请求，
 */
@Slf4j
@EnvelopeHandler(messageType = MessageType.CS_ENTER_WORLD, mapperClass = EnterWorldRequestHandler.MessageMapper.class)
public class EnterWorldRequestHandler implements IServerRequestHandler<EnterWorldRequest, EnterWorldResponse> {

    private final WorldService worldService;

    public EnterWorldRequestHandler(WorldService worldService) {
        this.worldService = worldService;
    }

    @Override
    public Mono<EnterWorldResponse> handle(EnterWorldRequest request, RequestContext context) {
        log.info("enter world");
        Session session = context.getSession();
        Optional<Entity> entity = session.attr(SessionAttrKeys.CLIENT).get();
        if(entity.isEmpty()){
            return Mono.error(new IllegalStateException("客户端不存在"));
        }
        Entity client = entity.get();

        return worldService.enterWorld(client)
                .then(Mono.just(EnterWorldResponse.newBuilder()
                        .setAccpet(true)
                        .build()));
    }

    public static class MessageMapper implements IMessageMapper<EnterWorldResponse, EnterWorldRequest>
    {

        @Override
        public byte[] serializeOutMessage(EnterWorldResponse message) {
            return message.toByteArray();
        }

        @Override
        public EnterWorldRequest deserializeInMessage(byte[] body) {
            try {
                return EnterWorldRequest.parseFrom(body);
            } catch (InvalidProtocolBufferException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
