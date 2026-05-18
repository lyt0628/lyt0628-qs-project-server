package top.kzre.neframework.envelope;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.neframework.envelope.protocol.Envelope;

public class TypedRequestExecutor<T, R> implements RequestExecutor {

    private final int messageType;
    private final String routeKey;
    private final IMessageMapper<T, R> mapper;

    public TypedRequestExecutor(int messageType, String routeKey, IMessageMapper<T, R> mapper) {
        this.messageType = messageType;
        this.routeKey = routeKey;
        this.mapper = mapper;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Mono<Object> execute(RequestSender sender, Object request) {
        T typedRequest = (T) request; // 安全的，注册时已保证类型
        byte[] payload = mapper.serializeOutMessage(typedRequest);
        Envelope envelope = new Envelope(messageType, payload);
        // 如果有 routeKey，可以设置到 envelope 中
        if (routeKey != null && !routeKey.isEmpty()) {
            envelope.setRouteKey(routeKey.getBytes());
        }
        return sender.sendRequest(envelope)
                .map(respEnvelope -> {
                    R response = mapper.deserializeInMessage(respEnvelope.getPayload());
                    return (Object) response;
                });
    }

    @Override
    @SuppressWarnings("unchecked")
    public Flux<Object> executeStream(StreamRequestSender streamSender, Object request) {
        T typedRequest = (T) request;
        byte[] payload = mapper.serializeOutMessage(typedRequest);
        Envelope envelope = new Envelope(messageType, payload);
        if (routeKey != null && !routeKey.isEmpty()) {
            envelope.setRouteKey(routeKey.getBytes());
        }
        return streamSender.sendStreamRequest(envelope)
                .map(respEnvelope -> {
                    R response = mapper.deserializeInMessage(respEnvelope.getPayload());
                    return (Object) response;
                });
    }
}