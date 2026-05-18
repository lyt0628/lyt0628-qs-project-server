package top.kzre.neframework.network.handler;

import com.google.protobuf.ByteString;
import icu.lyt0628.qs.proto.msg.v1.Envelope;
import icu.lyt0628.qs.proto.msg.v1.MessageKind;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.extern.slf4j.Slf4j;
import top.kzre.neframework.network.ChannelAttrKeys;
import top.kzre.neframework.network.DefaultRequestContext;
import top.kzre.neframework.network.DefaultRequestHandlerDispatcher;
import top.kzre.neframework.network.Session;

import java.time.Instant;

@Slf4j
@ChannelHandler.Sharable
public class RequestMessageHandler extends ChannelInboundHandlerAdapter {

    private final DefaultRequestHandlerDispatcher dispatcher;

    public RequestMessageHandler(DefaultRequestHandlerDispatcher dispatcher) {
        this.dispatcher = dispatcher;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {

        if (!(msg instanceof Envelope envelope)) {
            ctx.fireChannelRead(msg);
            return;
        }

        // 只处理请求消息
        if (envelope.getKind() != MessageKind.MESSAGE_KIND_REQUEST
                && envelope.getEndOfStream()) { // endOfStream==true时候，表示流请求
            ctx.fireChannelRead(msg);
            return;
        }

        Session session = ctx.channel().attr(ChannelAttrKeys.SESSION).get();
        if (session == null) {
            log.warn("No session bound to channel, closing connection");
            ctx.close();
            return;
        }

        String path = envelope.getPath();
        String tag = envelope.getTag();
        log.info("Handling request: path={}, tag={}", path, tag);

        // 构建极简上下文
        DefaultRequestContext context = new DefaultRequestContext(
                path,
                tag,
                envelope.getTimestamp(),
                session
        );

        byte[] payload = envelope.getPayload().toByteArray();

        // 分发并处理响应
        dispatcher.dispatch(context, payload)
                .subscribe(
                        responseBytes -> {
                            // 有响应数据，通过 session 发送
                            Envelope resp = Envelope.newBuilder()
                                    .setPath(path)
                                    .setTag(tag)
                                    .setTimestamp(Instant.now().toEpochMilli())
                                    .setKind(MessageKind.MESSAGE_KIND_RESPONSE)
                                    .setPayload(ByteString.copyFrom(responseBytes))
                                    .build();
                            session.send(resp).subscribe(
                                    v -> log.debug("Response sent for path={}, tag={}", path, tag),
                                    err -> log.error("Failed to send response for path={}, tag={}: {}", path, tag, err.getMessage())
                            );
                        },
                        error -> {
                            // 处理异常，可设置错误并发送错误响应
                            log.warn("Request processing failed for path={}, tag={}: {}", path, tag, error.getMessage());
                            context.setError(500, error.getMessage());
                            Envelope err = Envelope.newBuilder()
                                    .setPath(path)
                                    .setTag(tag)
                                    .setTimestamp(Instant.now().toEpochMilli())
                                    .setKind(MessageKind.MESSAGE_KIND_RESPONSE)
                                    .setErrorCode(500)
                                    .setErrorMessage(error.getMessage())
                                    .build();
                            session.send(err).subscribe(
                                    v -> log.debug("Error response sent for path={}, tag={}", path, tag),
                                    ex -> log.error("Failed to send error response for path={}, tag={}: {}", path, tag, ex.getMessage())
                            );
                        }
                );
        // 若 Mono 为空，则不发送任何消息，符合通知类需求
    }
}