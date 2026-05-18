package top.kzre.neframework.network.handler;

import com.google.protobuf.ByteString;
import icu.lyt0628.qs.proto.msg.v1.Envelope;
import icu.lyt0628.qs.proto.msg.v1.MessageKind;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;
import top.kzre.neframework.network.*;

import java.util.concurrent.ConcurrentHashMap;

@ChannelHandler.Sharable
public class StreamMessageHandler extends ChannelInboundHandlerAdapter {

    private final DefaultStreamHandlerRegistry streamRegistry;
    private final ConcurrentHashMap<String, StreamContext> streamMap = new ConcurrentHashMap<>();

    public StreamMessageHandler(DefaultStreamHandlerRegistry streamRegistry) {
        this.streamRegistry = streamRegistry;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        if (msg instanceof Envelope envelope) {
            if (envelope.getKind() == MessageKind.MESSAGE_KIND_STREAM
                    || (envelope.getKind() == MessageKind.MESSAGE_KIND_REQUEST && !envelope.getEndOfStream())) {
                handleInboundStream(ctx, envelope);
                return;
            }
        }
        ctx.fireChannelRead(msg);
    }

    private void handleInboundStream(ChannelHandlerContext ctx, Envelope envelope) {
        String tag = envelope.getTag();
        StreamContext context = streamMap.get(tag);

        if (context != null) {
            // 注入消息（内部会处理 end_of_stream 仅完成输入端）
            context.acceptIncoming(envelope);
        } else {
            buildStreamContext(ctx, envelope);
        }
        // 注意：这里不再根据 end_of_stream 清理上下文。
        // 上下文由输出流完成/错误时自动清理，确保服务器可以继续推送。
    }

    private void buildStreamContext(ChannelHandlerContext ctx, Envelope firstEnvelope) {
        String path = firstEnvelope.getPath();
        String tag = firstEnvelope.getTag();

        if (!streamRegistry.contains(path)) {
            sendError(ctx, tag, path, 404, "Stream handler not found: " + path);
            return;
        }

        StreamProcessor processor = streamRegistry.getStreamProcessor(path);
        Sinks.Many<byte[]> sinkIn = Sinks.many().multicast().onBackpressureBuffer();

        Session session = ctx.channel().attr(ChannelAttrKeys.SESSION).get();
        RequestContext requestContext = DefaultRequestContext.of(firstEnvelope, session);

        Flux<byte[]> outputFlux = processor.process(sinkIn.asFlux(), requestContext);

        StreamContext context = new StreamContext(tag, path, sinkIn);
        streamMap.put(tag, context);

        Disposable outputSub = subscribeOutput(ctx, context, outputFlux);
        context.setOutputSubscription(outputSub);

        // 注入第一条消息
        context.acceptIncoming(firstEnvelope);
    }

    private Disposable subscribeOutput(ChannelHandlerContext ctx, StreamContext context, Flux<byte[]> outputFlux) {
        String path = context.path;
        String tag = context.tag;
        return outputFlux.subscribe(
                responseBytes -> {
                    Envelope out = Envelope.newBuilder()
                            .setPath(path)
                            .setTag(tag)
                            .setKind(MessageKind.MESSAGE_KIND_STREAM)
                            .setPayload(ByteString.copyFrom(responseBytes))
                            .build();
                    ctx.writeAndFlush(out);
                },
                error -> {
                    sendError(ctx, tag, path, 500, error.getMessage());
                    cleanupContext(tag);
                },
                () -> {
                    Envelope end = Envelope.newBuilder()
                            .setPath(path)
                            .setTag(tag)
                            .setKind(MessageKind.MESSAGE_KIND_STREAM)
                            .setEndOfStream(true)
                            .build();
                    ctx.writeAndFlush(end);
                    cleanupContext(tag);
                }
        );
    }

    private void cleanupContext(String tag) {
        StreamContext context = streamMap.remove(tag);
        if (context != null) {
            context.cleanup();
        }
    }

    private void sendError(ChannelHandlerContext ctx, String tag, String path, int code, String message) {
        Envelope error = Envelope.newBuilder()
                .setPath(path)
                .setTag(tag)
                .setKind(MessageKind.MESSAGE_KIND_STREAM)
                .setErrorCode(code)
                .setErrorMessage(message)
                .setEndOfStream(true)
                .build();
        ctx.writeAndFlush(error);
    }

    // 内部类 StreamContext 保持不变
    private static class StreamContext {
        final String tag;
        final String path;
        private final Sinks.Many<byte[]> sinkIn;
        private Disposable outputSubscription;

        StreamContext(String tag, String path, Sinks.Many<byte[]> sinkIn) {
            this.tag = tag;
            this.path = path;
            this.sinkIn = sinkIn;
        }

        StreamContext(String tag, String path) {
            this(tag, path, null);
        }

        void setOutputSubscription(Disposable sub) {
            this.outputSubscription = sub;
        }

        void acceptIncoming(Envelope envelope) {
            if (sinkIn == null) return;
            if (envelope.getEndOfStream()) {
                sinkIn.tryEmitComplete();
                return;
            }
            byte[] payload = envelope.getPayload().toByteArray();
            sinkIn.tryEmitNext(payload);
        }

        void cleanup() {
            if (outputSubscription != null && !outputSubscription.isDisposed()) {
                outputSubscription.dispose();
            }
            if (sinkIn != null) {
                sinkIn.tryEmitComplete();
            }
        }
    }
}