package top.kzre.neframework.envelope.protocol;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import top.kzre.neframework.envelope.InvalidEnvelopeFrameException;

import java.util.List;

@Slf4j
public class EnvelopeFrameDecoder extends ByteToMessageDecoder {

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) {
        while (in.readableBytes() >= 7) {
            in.markReaderIndex();

            int totalLength = in.readUnsignedShort();
            log.debug("Decoding frame: totalLength={}, readableBytes={}", totalLength, in.readableBytes());

            if (totalLength < 7 || totalLength > 65535) {
                String hexDump = ByteBufUtil.hexDump(in);
                log.error("Invalid totalLength={}. Full buffer (hex): {}", totalLength, hexDump);
                in.clear();
                throw new InvalidEnvelopeFrameException(
                        "Invalid total length: " + totalLength + ". Buffer hex: " + hexDump);
            }

            if (in.readableBytes() < totalLength - 2) {
                in.resetReaderIndex();
                break;
            }

            int messageType = in.readUnsignedShort();
            byte flags = in.readByte();
            int sequence = in.readUnsignedShort();

            byte[] routeKey = null;
            int headerLen = 7;
            if ((flags & 0x80) != 0) {
                if (in.readableBytes() < 1) {
                    in.resetReaderIndex();
                    break;
                }
                int routeKeyLen = in.readUnsignedByte();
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