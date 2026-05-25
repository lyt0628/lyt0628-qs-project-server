package top.kzre.neframework.envelope;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.neframework.envelope.constant.ChannelAttrKeys;
import top.kzre.neframework.envelope.constant.EnvelopeFlags;
import top.kzre.neframework.envelope.protocol.Envelope;

import java.net.SocketException;


@Slf4j
public class ServerDispatchHandler extends ChannelInboundHandlerAdapter {

    private final DefaultRequestHandlerRegistry registry;
    private ChannelRequestSender pendingManager;

    public ServerDispatchHandler(DefaultRequestHandlerRegistry registry) {
        this.registry = registry;
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        if (cause instanceof SocketException) {
            log.debug("Connection reset by peer: {}", ctx.channel().remoteAddress());
        } else {
            log.warn("Unexpected exception in pipeline", cause);
        }
        ctx.close();
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        pendingManager = new ChannelRequestSender(ctx);

        Session session = new Session(ctx, pendingManager);
        Channel channel = ctx.channel();
        channel.attr(ChannelAttrKeys.SESSION_KEY).setIfAbsent(session);
        ctx.fireChannelActive();
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        var session = ctx.channel().attr(ChannelAttrKeys.SESSION_KEY).getAndSet(null);
        if (session != null) {
            session.notifyChannelClose();
        }
        ctx.fireChannelInactive();
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        if (!(msg instanceof Envelope envelope)) {
            ctx.fireChannelRead(msg);
            return;
        }

        log.info("Received Envelope: messageType={}, flags=0x{}, sequence={}, payloadSize={}",
                envelope.getMessageType(),
                Integer.toHexString(envelope.getFlags() & 0xFF),
                envelope.getSequence(),
                envelope.getPayload() != null ? envelope.getPayload().length : 0);

        // 响应包直接交给 pendingManager 处理
        if ((envelope.getFlags() & EnvelopeFlags.REQUEST_FLAG) == 0) {
            pendingManager.onResponse(envelope);
            return;
        }

        // 业务请求分发
        int messageType = envelope.getMessageType();
        DefaultRequestHandlerRegistry.RequestHandlerEntry entry = registry.get(messageType);
        if (entry == null) return;

        Session session = ctx.channel().attr(ChannelAttrKeys.SESSION_KEY).get();
        RequestContext context = new RequestContext(envelope, session);
        Object requestObj = entry.deserialize.deserialize(envelope.getPayload());

        if (entry.singleHandler != null) {
            Mono<Object> mono = entry.singleHandler.handle(requestObj, context);
            mono.subscribe(
                    resp -> {
                        byte[] body = entry.serialize.serialize(resp);
                        Envelope respEnv = new Envelope(messageType, body);
                        sendResponse(envelope, session, respEnv, ctx);
                    },
                    error -> log.error("Handler error for messageType={}, stackTrack={}", messageType, error.getStackTrace())
            );
        } else if (entry.streamHandler != null) {
            Flux<Object> flux = entry.streamHandler.handle(requestObj, context);
            flux.subscribe(
                    item -> {
                        byte[] body = entry.serialize.serialize(item);
                        Envelope respEnv = new Envelope(messageType, body);
                        sendResponse(envelope, session, respEnv, ctx);
                    },
                    error -> {
                        Envelope endEnv = new Envelope(messageType, new byte[0]);
                        endEnv.setFlags(EnvelopeFlags.END_OF_STREAM_FLAG);
                        sendResponse(envelope, session, endEnv, ctx);
                    },
                    () -> {
                        Envelope endEnv = new Envelope(messageType, new byte[0]);
                        endEnv.setFlags(EnvelopeFlags.END_OF_STREAM_FLAG);
                        sendResponse(envelope, session, endEnv, ctx);
                    }
            );
        }
    }

    /**
     * 根据原始请求构造并发送响应信封。
     */
    private void sendResponse(Envelope requestEnvelope, Session session, Envelope response, ChannelHandlerContext context) {
        if (response == null) {
            throw new IllegalArgumentException("response must not be null");
        }
        try {
            response.setSequence(requestEnvelope.getSequence());
            response.setFlags((byte) (requestEnvelope.getFlags() & ~EnvelopeFlags.REQUEST_FLAG));
            response.setMessageType(requestEnvelope.getMessageType());
            context.writeAndFlush(response);
        } catch (Exception e) {
            log.error("Error sending response", e);
        }
    }
}