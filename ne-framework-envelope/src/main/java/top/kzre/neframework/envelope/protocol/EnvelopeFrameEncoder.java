package top.kzre.neframework.envelope.protocol;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * 将 {@link Envelope} 对象序列化为二进制帧（大端），与 C# 端 {@code EnvelopeFrameEncoder} 完全一致。
 */
@Slf4j
public class EnvelopeFrameEncoder extends MessageToMessageEncoder<Envelope> {

    @Override
    protected void encode(ChannelHandlerContext ctx, Envelope env, List<Object> out) {
        byte[] payload = env.getPayload();
        byte[] routeKey = env.getRouteKey();

        // 计算头部大小
        int headerLen = 7;
        if (env.hasRouteKey() && routeKey != null) {
            headerLen += 1 + routeKey.length;
        }

        int totalLen = headerLen + (payload != null ? payload.length : 0);
        if (totalLen > 65535) {
            throw new IllegalArgumentException("Envelope total length exceeds 65535");
        }

        ByteBuf buf = ctx.alloc().buffer(totalLen);

        // 写入 TotalLength (大端)
        buf.writeShort(totalLen);
        // MessageType (大端)
        buf.writeShort(env.getMessageType());
        // Flags
        buf.writeByte(env.getFlags());
        // Sequence (大端)
        buf.writeShort(env.getSequence());

        // 写入路由键
        if (env.hasRouteKey() && routeKey != null) {
            buf.writeByte(routeKey.length);
            buf.writeBytes(routeKey);
        }

        // 写入负载
        if (payload != null) {
            buf.writeBytes(payload);
        }

        log.info("encode a envelope frame, messageType={}", env.getMessageType());
        out.add(buf);
    }
}