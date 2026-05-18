package top.kzre.negame.game.world.requesthandler;

import com.google.protobuf.InvalidProtocolBufferException;
import icu.lyt0628.qs.core.client.spawn.SpawnService;
import icu.lyt0628.qs.core.client.spawn.SpawnServiceImpl;
import icu.lyt0628.qs.core.service.ClientLifecycleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import top.kzre.neframework.config.RequestMapping;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.envelope.IMessageMapper;
import top.kzre.neframework.envelope.IServerRequestHandler;
import top.kzre.neframework.envelope.RequestContext;
import top.kzre.neframework.envelope.Session;
import top.kzre.neframework.envelope.spring.annotation.EnvelopeHandler;

import top.kzre.negame.constant.SessionAttrKeys;
import top.kzre.negame.messages.MessageType;
import top.kzre.negame.messages.msg.world.v1.EnterWorldRequest;
import top.kzre.negame.messages.msg.world.v1.EnterWorldResponse;


import java.util.Optional;

/**
 * 进入游戏世界的请求，
 *
 */
@Slf4j
@EnvelopeHandler(messageType = MessageType.CS_ENTER_WORLD, mapperClass = EnterWorldRequestHandler.MessageMapper.class)
public class EnterWorldRequestHandler implements IServerRequestHandler<EnterWorldRequest, EnterWorldResponse> {

    private final ClientLifecycleService lifecycleService;

    public EnterWorldRequestHandler(ClientLifecycleService lifecycleService) {
        this.lifecycleService = lifecycleService;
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

        return lifecycleService.enterWorld(client)
                .then(Mono.just(EnterWorldResponse.newBuilder()
                        .setAccpet(true)
                        .build()));
    }

    @Component
    public static class MessageMapper implements IMessageMapper<EnterWorldResponse, EnterWorldRequest>
    {

        @Override
        public byte[] serializeOutMessage(EnterWorldResponse data) {
            return data.toByteArray();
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
