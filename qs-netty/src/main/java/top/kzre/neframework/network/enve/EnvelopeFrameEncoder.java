package top.kzre.neframework.network.enve;


import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;
import java.util.List;

/**
 * 将 Envelope 对象序列化为二进制帧（大端）。
 */
public class EnvelopeFrameEncoder extends MessageToMessageEncoder<Envelope> {

    @Override
    protected void encode(ChannelHandlerContext ctx, Envelope env, List<Object> out) {
        // 计算总长度
        int headerLen = 7;
        byte[] routeKey = env.getRouteKey();
        if (env.hasRouteKey() && routeKey != null) {
            headerLen += 1 + routeKey.length;
        }
        int totalLen = headerLen + env.getPayload().length;
        if (totalLen > 65535) {
            throw new IllegalArgumentException("Envelope too large");
        }

        ByteBuf buf = ctx.alloc().buffer(totalLen);

        // 写入总长度（大端）
        buf.writeShort(totalLen);
        // 消息类型
        buf.writeShort(env.getMessageType());
        // 标志位
        buf.writeByte(env.getFlags());
        // 序列号
        buf.writeShort(env.getSequence());

        // 路由键（如果需要）
        if (env.hasRouteKey() && routeKey != null) {
            buf.writeByte(routeKey.length);
            buf.writeBytes(routeKey);
        }

        // 负载
        buf.writeBytes(env.getPayload());

        out.add(buf);
    }
}