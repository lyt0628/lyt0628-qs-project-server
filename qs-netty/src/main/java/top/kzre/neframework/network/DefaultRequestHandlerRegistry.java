package top.kzre.neframework.network;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class DefaultRequestHandlerRegistry implements RequestHandlerRegistry {

    private final ConcurrentHashMap<String, DefaultRequestProcessor<?, ?>> handlerMap = new ConcurrentHashMap<>();

    @Override
    public <T, R> void register(String path, RequestHandler<T, R> handler, MessageMapper<R, T> mapper) {
        handlerMap.put(path, new DefaultRequestProcessor<>(handler, mapper));
    }


    public Optional<RequestProcessor> getProcessor(String path) {
        return Optional.ofNullable(handlerMap.get(path));
    }

    /**
     * 内部处理器，绑定泛型请求/响应类型，封装序列化与业务调用。
     */
    @RequiredArgsConstructor
    @Getter
    private static class DefaultRequestProcessor<T, R> implements RequestProcessor {
        private final RequestHandler<T, R> handler;
        private final MessageMapper<R, T> mapper; // 泛型含义：Resp→响应, Req→请求

        @Override
        public Mono<byte[]> process(RequestContext context, byte[] data) {
            return Mono.fromCallable(() -> {
                        // 反序列化请求
                        return mapper.deserializeInMessage(data);
                    })
                    .flatMap(request -> handler.handle(request, context))
                    .map(mapper::serializeOutMessage)
                    .doOnError(ex -> log.error("Process failed: {}", ex.getMessage(), ex));
        }
    }
}