package top.kzre.neframework.network;

import com.google.protobuf.ByteString;
import icu.lyt0628.qs.proto.msg.v1.Envelope;
import icu.lyt0628.qs.proto.msg.v1.MessageKind;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class DefaultChannelRequestSender implements ChannelRequestSender {

    private final Session session;
    private final MessageMapperRegistry mapperRegistry;

    // 单次请求挂起映射
    private final ConcurrentHashMap<String, Sinks.One<byte[]>> pendingRequests = new ConcurrentHashMap<>();

    // 入站 Envelope 流（由外部 onResponse 喂入）
    private final Sinks.Many<Envelope> inboundSink =
            Sinks.many().multicast().onBackpressureBuffer();
    private final Flux<Envelope> inboundFlux = inboundSink.asFlux();

    public DefaultChannelRequestSender(Session session, MessageMapperRegistry mapperRegistry) {
        this.session = session;
        this.mapperRegistry = mapperRegistry;
    }

    // ==================== 单次请求 ====================
    @Override
    public <T, R> Mono<R> request(Request<T> request) {
        String path = request.getPath();
        T data = request.getData();
        String tag = UUID.randomUUID().toString();

        MessageMapper<T, R> mapper = mapperRegistry.get(path);
        byte[] payload = mapper.serializeOutMessage(data);

        Envelope envelope = Envelope.newBuilder()
                .setPath(path)
                .setTag(tag)
                .setTimestamp(Instant.now().toEpochMilli())
                .setKind(MessageKind.MESSAGE_KIND_REQUEST)
                .setPayload(ByteString.copyFrom(payload))
                .build();

        session.send(envelope).subscribe();

        if (!request.isExpectingResponse()) {
            return Mono.empty();
        }

        Sinks.One<byte[]> sink = Sinks.one();
        pendingRequests.put(tag, sink);
        return sink.asMono()
                .map(mapper::deserializeInMessage)
                .doFinally(signal -> pendingRequests.remove(tag));
    }

    // ==================== 单请求 → 流响应 ====================
    @Override
    public <T, R> Flux<R> requestStream(Request<T> request) {
        // 包装成单元素 Flux，再委托给双向流版本
        StreamRequest<T> streamReq = new StreamRequest<T>() {
            @Override
            public Flux<T> getData() {
                return Flux.just(request.getData());
            }
            @Override
            public String getPath() {
                return request.getPath();
            }
        };
        return requestStream(streamReq);
    }

    // ==================== 双向流 ====================
    @Override
    public <T, R> Flux<R> requestStream(StreamRequest<T> streamRequest) {
        return Flux.defer(() -> {
            String path = streamRequest.getPath();
            String tag = UUID.randomUUID().toString();

            // 从注册表获取映射器（运行时强制转换，注册时已保证类型正确）
            MessageMapper<T, R> mapper = mapperRegistry.get(path);

            // 响应字节 Sink，下游将通过反序列化得到 R
            Sinks.Many<byte[]> responseSink = Sinks.many().unicast().onBackpressureBuffer();

            // 创建内部控制器，负责发送和接收的生命周期
            StreamBoss<T, R> boss = new StreamBoss<>(this, tag, path, mapper, responseSink);

            // 订阅请求数据流，逐个发送
            streamRequest.getData().subscribe(
                    data -> boss.onNext(data),
                    error -> boss.onRequestError(error),
                    () -> boss.onRequestComplete()
            );

            // 订阅入站流，过滤本流的响应帧
            reactor.core.Disposable responseSub = inboundFlux
                    .filter(env -> env.getTag().equals(tag) && env.getKind() == MessageKind.MESSAGE_KIND_STREAM)
                    .subscribe(
                            env -> boss.onResponse(env),
                            error -> boss.onResponseError(error),
                            () -> boss.onResponseCompleted()
                    );

            // 将响应字节流转为业务对象流，并在结束时清理
            Flux<R> responseFlux = responseSink.asFlux()
                    .map(bytes -> mapper.deserializeInMessage(bytes))
                    .doFinally(signal -> {
                        responseSub.dispose();
                        responseSink.tryEmitComplete();
                    });

            return responseFlux;
        });
    }

    // ==================== 外部喂入 Envelope ====================
    public void onResponse(Envelope envelope) {
        if (envelope == null) return;

        // 先处理单次请求的响应
        if (envelope.getKind() == MessageKind.MESSAGE_KIND_RESPONSE) {
            String tag = envelope.getTag();
            Sinks.One<byte[]> sink = pendingRequests.remove(tag);
            if (sink != null) {
                byte[] body = envelope.getPayload().toByteArray();
                sink.tryEmitValue(body);
            }
        }

        // 所有 Envelope 都推入全局流，供流式处理使用
        inboundSink.tryEmitNext(envelope);
    }

    // ==================== 辅助方法 ====================
    private void sendTerminationFrame(String path, String tag, int errorCode, String message) {
        Envelope.Builder builder = Envelope.newBuilder()
                .setPath(path != null ? path : "")
                .setTag(tag)
                .setKind(MessageKind.MESSAGE_KIND_STREAM)
                .setEndOfStream(true)
                .setErrorCode(errorCode);
        if (message != null) builder.setErrorMessage(message);
        session.send(builder.build()).subscribe();
    }

    // ==================== 内部控制器 ====================
    private class StreamBoss<T, R> {
        private final DefaultChannelRequestSender sender;
        private final String tag;
        private final String path;
        private final MessageMapper<T, R> mapper;
        private final Sinks.Many<byte[]> responseSink;

        // 0=运行中, 1=已完成
        private final AtomicInteger sourceCompleted = new AtomicInteger(0);
        private final AtomicInteger responseCompleted = new AtomicInteger(0);

        StreamBoss(DefaultChannelRequestSender sender, String tag, String path,
                   MessageMapper<T, R> mapper, Sinks.Many<byte[]> responseSink) {
            this.sender = sender;
            this.tag = tag;
            this.path = path;
            this.mapper = mapper;
            this.responseSink = responseSink;
        }

        void onNext(T data) {
            byte[] payload = mapper.serializeOutMessage(data);
            Envelope envelope = Envelope.newBuilder()
                    .setPath(path)
                    .setTag(tag)
                    .setTimestamp(Instant.now().toEpochMilli())
                    .setKind(MessageKind.MESSAGE_KIND_STREAM)
                    .setPayload(ByteString.copyFrom(payload))
                    .build();
            sender.session.send(envelope).subscribe();
        }

        void onRequestError(Throwable error) {
            if (sourceCompleted.compareAndSet(0, 1)) {
                sender.sendTerminationFrame(path, tag, 500, error.getMessage());
                responseSink.tryEmitError(error);
            }
        }

        void onRequestComplete() {
            if (sourceCompleted.compareAndSet(0, 1)) {
                sender.sendTerminationFrame(path, tag, 0, null);
                checkComplete();
            }
        }

        void onResponse(Envelope envelope) {
            if (envelope.getEndOfStream()) {
                if (responseCompleted.compareAndSet(0, 1)) {
                    responseSink.tryEmitComplete();
                    checkComplete();
                }
            } else {
                byte[] body = envelope.getPayload().toByteArray();
                responseSink.tryEmitNext(body);
            }
        }

        void onResponseError(Throwable error) {
            if (responseCompleted.compareAndSet(0, 1)) {
                responseSink.tryEmitError(error);
                checkComplete();
            }
        }

        void onResponseCompleted() {
            // 全局流通常不完成，此方法仅用于保护
            if (responseCompleted.compareAndSet(0, 1)) {
                responseSink.tryEmitComplete();
                checkComplete();
            }
        }

        private void checkComplete() {
            if (sourceCompleted.get() == 1 && responseCompleted.get() == 1) {
                responseSink.tryEmitComplete();
            }
        }
    }
}