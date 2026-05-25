package top.kzre.negame.gateway.util;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import top.kzre.neframework.envelope.IMessageMapper;
import top.kzre.neframework.envelope.IServerRequestHandler;
import top.kzre.neframework.envelope.RequestContext;
import top.kzre.neframework.envelope.spring.annotation.EnvelopeHandler;
import top.kzre.negame.messages.MessageType;

import java.nio.charset.StandardCharsets;

@Slf4j
@EnvelopeHandler(messageType = MessageType.CS_HELLO, mapperClass = HelloRequestHandler.class)
public class HelloRequestHandler implements
        IServerRequestHandler<HelloRequestHandler.HelloRequest, HelloRequestHandler.HelloResponse>,
        IMessageMapper<HelloRequestHandler.HelloResponse, HelloRequestHandler.HelloRequest> {
    @Override
    public Mono<HelloResponse> handle(HelloRequest request, RequestContext context) {
        log.info("get client connected successfully.");
        return Mono.just(new HelloResponse("hello"));
    }

    @Override
    public byte[] serializeOutMessage(HelloResponse message) {
        return message.message.getBytes(StandardCharsets.US_ASCII);
    }

    @Override
    public HelloRequest deserializeInMessage(byte[] body) {
        return new HelloRequest();
    }

    public static class HelloRequest {
    }

    @Data
    @AllArgsConstructor
    public static class HelloResponse {
        private String message;
    }
}
