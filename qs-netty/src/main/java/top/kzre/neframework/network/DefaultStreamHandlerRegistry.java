package top.kzre.neframework.network;

import reactor.core.publisher.Flux;

import java.util.concurrent.ConcurrentHashMap;

public class DefaultStreamHandlerRegistry implements StreamHandlerRegistry {
    private final ConcurrentHashMap<String, StreamProcessor> processors = new ConcurrentHashMap<>();

    @Override
    public <TIn, TOut> void register(String path, MessageMapper<TOut, TIn> mapper, StreamHandler<TIn, TOut> handler) {
        processors.put(path, new DefaultStreamProcessor<>(mapper, handler));
    }

    public StreamProcessor getStreamProcessor(String path) {
        StreamProcessor processor = processors.get(path);
        if (processor == null) {
            throw new IllegalArgumentException("No stream processor for path: " + path);
        }
        return processor;
    }

//    @Override
    public boolean contains(String path) {
        return processors.containsKey(path);
    }

    /**
     * 内部实现，封装了泛型类型信息，负责反序列化→调用业务处理器→序列化
     */
    private static class DefaultStreamProcessor<TIn, TOut> implements StreamProcessor {
        private final MessageMapper<TOut, TIn> mapper;
        private final StreamHandler<TIn, TOut> handler;

        DefaultStreamProcessor(MessageMapper<TOut, TIn> mapper, StreamHandler<TIn, TOut> handler) {
            this.mapper = mapper;
            this.handler = handler;
        }

        @Override
        public Flux<byte[]> process(Flux<byte[]> input, RequestContext context) {
            // 将字节流转换为 TIn 流
            Flux<TIn> requestStream = input.map(bytes -> {
                try {
                    return mapper.deserializeInMessage(bytes);
                } catch (Exception e) {
                    throw new RuntimeException("Failed to deserialize stream message", e);
                }
            });
            // 调用业务处理器
            Flux<TOut> responseStream = handler.handle(requestStream, context);
            // 将 TOut 流转换为字节流
            return responseStream.map(response -> {
                try {
                    return mapper.serializeOutMessage(response);
                } catch (Exception e) {
                    throw new RuntimeException("Failed to serialize stream response", e);
                }
            });
        }
    }
}