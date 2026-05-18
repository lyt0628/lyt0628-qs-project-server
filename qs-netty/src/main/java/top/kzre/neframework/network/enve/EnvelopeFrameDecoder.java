package top.kzre.neframework.network.enve;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import java.util.List;

/**
 * 将 TCP 字节流按照自定义二进制头切割为完整的 Envelope 对象。
 */
public class EnvelopeFrameDecoder extends ByteToMessageDecoder {

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) {
        while (in.readableBytes() >= 7) { // 最小头部长度
            in.markReaderIndex();

            // 读取总长度（大端）
            int totalLength = in.readUnsignedShort();
            if (totalLength < 7 || totalLength > 65535) {
                // 非法长度，丢弃缓冲区
                in.clear();
                return;
            }

            if (in.readableBytes() < totalLength - 2) { // 已读2字节
                in.resetReaderIndex();
                break;
            }

            // 读取固定头部字段
            int messageType = in.readUnsignedShort();
            byte flags = in.readByte();
            int sequence = in.readUnsignedShort();

            byte[] routeKey = null;
            int headerLen = 7;

            // 处理路由扩展
            if ((flags & 0x80) != 0) {
                if (in.readableBytes() < 1) {
                    in.resetReaderIndex();
                    break;
                }
                int routeKeyLen = in.readUnsignedByte(); // 1字节长度
                headerLen += 1 + routeKeyLen;
                if (in.readableBytes() < routeKeyLen) {
                    in.resetReaderIndex();
                    break;
                }
                routeKey = new byte[routeKeyLen];
                in.readBytes(routeKey);
            }

            int payloadLen = totalLength - headerLen;
            byte[] payload = new byte[payloadLen];
            in.readBytes(payload);

            Envelope env = new Envelope();
            env.setTotalLength(totalLength);
            env.setMessageType(messageType);
            env.setFlags(flags);
            env.setSequence(sequence);
            env.setRouteKey(routeKey);
            env.setPayload(payload);

            out.add(env);
        }
    }
}