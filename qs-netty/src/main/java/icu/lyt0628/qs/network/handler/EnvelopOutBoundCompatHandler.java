package icu.lyt0628.qs.network.handler;

import icu.lyt0628.qs.proto.GameResp;
import icu.lyt0628.qs.proto.msg.v1.Envelope;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;

/**
 * 出站协议适配器：将业务层写出的 Envelope 封装为 GameResp 再发送。
 * 配合 {@link EnvelopeInboundCompatHandler} 使用。
 */
public class EnvelopOutBoundCompatHandler extends ChannelOutboundHandlerAdapter {

    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
        if (msg instanceof Envelope envelope) {
            GameResp gameResp = GameResp.newBuilder()
                    .setEnvelope(envelope)
                    .build();
            // 将封装好的 GameResp 继续向下游出站（例如编码器）
            ctx.write(gameResp, promise);
        } else {
            // 其他消息直接透传（例如旧协议中的流数据）
            ctx.write(msg, promise);
        }
    }
}