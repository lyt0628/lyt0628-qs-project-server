package top.kzre.negame.auth.requesthandler;

import com.google.protobuf.InvalidProtocolBufferException;
import icu.lyt0628.qs.proto.msg.auth.v2.LogupRequest;
import icu.lyt0628.qs.proto.msg.auth.v2.LogupResponse;
import reactor.core.publisher.Mono;
import top.kzre.neframework.config.RequestMapping;
import top.kzre.neframework.network.RequestHandler;
import top.kzre.neframework.network.RequestContext;
import top.kzre.negame.auth.AuthService;
import top.kzre.negame.auth.model.LogupData;

@RequestMapping(path = "auth/logup", mapperClass = LogupRequestHandler.MessageMapper.class)
public class LogupRequestHandler implements RequestHandler<LogupRequest, LogupResponse> {

    private final AuthService authService;

    public LogupRequestHandler(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public Mono<LogupResponse> handle(LogupRequest msg, RequestContext context) {
        LogupData data = new LogupData();
        data.setUsername(msg.getUsername());
        data.setPassword(msg.getPassword());

        return authService.logup(data)
                .then(Mono.just(LogupResponse.newBuilder()
                        .setSuccess(true)
                        .setMessage("注册成功")
                        .build()))
                .onErrorResume(error -> Mono.just(LogupResponse.newBuilder()
                        .setSuccess(false)
                        .setMessage(error.getMessage() != null ? error.getMessage() : "注册失败")
                        .build()));
    }

    public static class MessageMapper implements top.kzre.neframework.network.MessageMapper<LogupResponse, LogupRequest> {

        @Override
        public byte[] serializeOutMessage(LogupResponse data) {
            return data.toByteArray();
        }

        @Override
        public LogupRequest deserializeInMessage(byte[] body) {
            try {
                return LogupRequest.parseFrom(body);
            } catch (InvalidProtocolBufferException e) {
                throw new RuntimeException("Failed to parse LogupRequest", e);
            }
        }
    }
}