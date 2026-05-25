package top.kzre.negame.gateway.net.requesthandler;


import com.google.protobuf.InvalidProtocolBufferException;


import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import top.kzre.neframework.envelope.IMessageMapper;
import top.kzre.neframework.envelope.IServerRequestHandler;
import top.kzre.neframework.envelope.RequestContext;
import top.kzre.neframework.envelope.spring.annotation.EnvelopeHandler;
import top.kzre.negame.messages.MessageType;
import top.kzre.negame.messages.msg.net.v1.Ping;
import top.kzre.negame.messages.msg.net.v1.Pong;

import java.time.Instant;

@Slf4j
@EnvelopeHandler(messageType = MessageType.CS_PING, mapperClass = PingRequestHandler.MessageMapper.class)
public class PingRequestHandler implements IServerRequestHandler<Ping, Pong>
{

    @Override
    public Mono<Pong> handle(Ping request, RequestContext context) {
        log.info("accept ping-pong request.");

        return Mono.just(Pong.newBuilder()
                .setTimestamp(Instant.now().toEpochMilli())
                .build());
    }

    public static class MessageMapper implements IMessageMapper<Pong, Ping>
    {

        @Override
        public byte[] serializeOutMessage(Pong message) {
            return message.toByteArray();
        }

        @Override
        public Ping deserializeInMessage(byte[] body) {
            try {
                return Ping.parseFrom(body);
            } catch (InvalidProtocolBufferException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
