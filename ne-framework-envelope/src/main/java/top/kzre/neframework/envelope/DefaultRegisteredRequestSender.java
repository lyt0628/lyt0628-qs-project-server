package top.kzre.neframework.envelope;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.neframework.envelope.protocol.Envelope;

@Slf4j
public class DefaultRegisteredRequestSender implements RegisteredRequestSender {

    private final RequestSender requestSender;
    private final StreamRequestSender streamRequestSender;
    private final InternalRequestRegistry registry;

    public DefaultRegisteredRequestSender(RequestSender requestSender,
                                          StreamRequestSender streamRequestSender,
                                          InternalRequestRegistry registry) {
        this.requestSender = requestSender;
        this.streamRequestSender = streamRequestSender;
        this.registry = registry;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> Mono<T> send(Object request) {
        log.info("send message. {}", request);

        RequestEntry entry = registry.getRegistration(request.getClass());
        if (entry == null) {
            return Mono.error(new IllegalArgumentException(
                    "未注册的请求类型: " + request.getClass().getName()));
        }
        if (entry.isStream()) {
            return Mono.error(new IllegalStateException(
                    "不能对标记为流的消息类型调用 Send，请使用 SendStream"));
        }

        // 序列化并构建 Envelope
        byte[] payload = entry.getMapper().serializeOutMessage(request);
        Envelope envelope = new Envelope(entry.getMessageType(), payload);

        // 发送单请求，返回 Mono<Envelope>，然后反序列化
        return requestSender.sendRequest(envelope)
                .map(respEnvelope -> {
                    Object responseObj = entry.getMapper().deserializeInMessage(respEnvelope.getPayload());
                    return (T) responseObj; // 强制转换到期望的响应类型
                });
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> Flux<T> SendStream(Object request) {
        RequestEntry entry = registry.getRegistration(request.getClass());
        if (entry == null) {
            return Flux.error(new IllegalArgumentException(
                    "未注册的请求类型: " + request.getClass().getName()));
        }
        if (!entry.isStream()) {
            return Flux.error(new IllegalStateException(
                    "不能对非流消息类型调用 SendStream，请使用 Send"));
        }

        byte[] payload = entry.getMapper().serializeOutMessage(request);
        Envelope envelope = new Envelope(entry.getMessageType(), payload);

        // 发送流请求，返回 Flux<Envelope>，逐个反序列化
        return streamRequestSender.sendStreamRequest(envelope)
                .map(respEnvelope -> {
                    Object responseObj = entry.getMapper().deserializeInMessage(respEnvelope.getPayload());
                    return (T) responseObj;
                });
    }
}