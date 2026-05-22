package top.kzre.negame.gateway.auth.handler;

import com.google.protobuf.InvalidProtocolBufferException;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import top.kzre.neframework.envelope.IMessageMapper;
import top.kzre.neframework.envelope.IServerRequestHandler;
import top.kzre.neframework.envelope.RequestContext;
import top.kzre.neframework.envelope.spring.annotation.EnvelopeHandler;
import top.kzre.negame.messages.MessageType;
import top.kzre.negame.messages.msg.auth.v1.TokenValidateRequest;
import top.kzre.negame.messages.msg.auth.v1.TokenValidateResponse;


@Slf4j
@EnvelopeHandler(messageType = MessageType.CS_VALIDATE_TOKEN, mapperClass = TokenValidateRequestHandler.class)
public class TokenValidateRequestHandler implements
        IServerRequestHandler<TokenValidateRequest, TokenValidateResponse>,
        IMessageMapper<TokenValidateResponse, TokenValidateRequest> {
    @Override
    public Mono<TokenValidateResponse> handle(TokenValidateRequest request, RequestContext context) {
        log.info("receive token validation request. token={}", request.getToken());
        return Mono.just(TokenValidateResponse.newBuilder()
                .setIsValid(false)
                .build());
    }

    @Override
    public byte[] serializeOutMessage(TokenValidateResponse message) {
        return message.toByteArray();
    }

    @Override
    public TokenValidateRequest deserializeInMessage(byte[] body) {
        try {
            return TokenValidateRequest.parseFrom(body);
        } catch (InvalidProtocolBufferException e) {
            throw new RuntimeException(e);
        }
    }
}
