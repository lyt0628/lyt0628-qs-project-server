package top.kzre.neframework.envelope;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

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

        RequestExecutor[] holder = new RequestExecutor[1];
        if (registry.tryGetExecutor(request.getClass(), holder)) {
            return Mono.error(new IllegalArgumentException(
                    "未注册的请求类型: " + request.getClass().getName()));
        }
        RequestExecutor executor = holder[0];

        return executor.execute(requestSender, request)
                .map(obj -> (T) obj);  // 安全转换，因为内部保证类型
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> Flux<T> SendStream(Object request) {
        RequestExecutor[] holder = new RequestExecutor[1];
        if (registry.tryGetExecutor(request.getClass(), holder)) {
            return Flux.error(new IllegalArgumentException(
                    "未注册的请求类型: " + request.getClass().getName()));
        }
        RequestExecutor executor = holder[0];

        return executor.executeStream(streamRequestSender, request)
                .map(obj -> (T) obj);
    }
}