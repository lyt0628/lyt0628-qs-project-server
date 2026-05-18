package icu.lyt0628.qs.network.handler;

import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.msg.v1.Envelope;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.extern.slf4j.Slf4j;

/**
 * 入站协议适配器：将收到的 GameReq 转换为 Envelope（如果包含），否则原样透传。
 * 配合 {@link EnvelopOutBoundCompatHandler} 使用，实现新旧协议的平滑迁移。
 */
@Slf4j
public class EnvelopeInboundCompatHandler extends ChannelInboundHandlerAdapter {

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof GameReq gameReq) {
            if (gameReq.hasEnvelope()) {
                Envelope envelope = gameReq.getEnvelope();
                log.info("Extracting Envelope from GameReq: path={}, tag={}, kind={}",
                        envelope.getPath(), envelope.getTag(), envelope.getKind());
                // 将拆出的信封直接传递给下游业务处理器
                ctx.fireChannelRead(envelope);
                return;
            }
        }
        // 非 GameReq 或没有信封的消息（例如旧的流消息），原封不动传递给下一个处理器
        log.trace("Passthrough message of type: {}", msg.getClass().getName());
        ctx.fireChannelRead(msg);
    }
}