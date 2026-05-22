package top.kzre.neframework.envelope;

import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import top.kzre.neframework.envelope.constant.EnvelopeFlags;
import top.kzre.neframework.envelope.protocol.Envelope;

@Slf4j
public class PushStreamEmitter implements PushStream {
    private final ChannelHandlerContext ctx;
    private final int messageType;
    private short sequence = 0;

    PushStreamEmitter(ChannelHandlerContext ctx, int messageType) {
        this.ctx = ctx;
        this.messageType = messageType;
    }

    @Override
    public void push(byte[] payload) {
        if (!ctx.channel().isActive()) {

            throw new IllegalStateException("Connection closed, cannot push progress");
        }
        Envelope env = new Envelope(messageType, payload);
        env.setSequence(sequence++);
        ctx.writeAndFlush(env);
    }

    @Override
    public void complete() {
        if (!ctx.channel().isActive()) {
            throw new IllegalStateException("Connection closed, cannot complete stream");
        }
        Envelope env = new Envelope(messageType, new byte[0]);
        env.setFlags(EnvelopeFlags.END_OF_STREAM_FLAG);
        env.setSequence(sequence++);
        ctx.writeAndFlush(env);
    }
}