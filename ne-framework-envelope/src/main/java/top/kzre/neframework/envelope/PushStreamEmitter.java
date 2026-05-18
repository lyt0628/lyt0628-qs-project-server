package top.kzre.neframework.envelope;

import io.netty.channel.ChannelHandlerContext;
import top.kzre.neframework.envelope.constant.EnvelopeFlags;
import top.kzre.neframework.envelope.protocol.Envelope;

public class PushStreamEmitter implements PushStream{
    private final ChannelHandlerContext ctx;
    private final int messageType;
    private short sequence = 0;

    PushStreamEmitter(ChannelHandlerContext ctx, int messageType) {
        this.ctx = ctx;
        this.messageType = messageType;
    }

    @Override
    public void push(byte[] payload) {
        Envelope env = new Envelope(messageType, payload);
        env.setSequence(sequence++);
        ctx.writeAndFlush(env);
    }

    @Override
    public void complete() {
        Envelope env = new Envelope(messageType, new byte[0]);
        env.setFlags(EnvelopeFlags.END_OF_STREAM_FLAG);
        env.setSequence(sequence++);
        ctx.writeAndFlush(env);
    }
}