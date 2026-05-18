package top.kzre.neframework.network.handler;

import icu.lyt0628.qs.proto.msg.v1.Envelope;
import icu.lyt0628.qs.proto.msg.v1.MessageKind;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import top.kzre.neframework.network.*;

import java.util.Optional;

@ChannelHandler.Sharable
public class ResponseMessageHandler extends ChannelInboundHandlerAdapter {

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof Envelope envelope &&
                envelope.getKind() == MessageKind.MESSAGE_KIND_RESPONSE) {
            var sessionAttr = ctx.channel().attr(ChannelAttrKeys.SESSION);
            Session session = sessionAttr.get();
            Optional<ChannelRequestSender> channelRequestSenderOptional = session.attr(SessionAttrKeys.REQUEST_SENDER).get();
            channelRequestSenderOptional.ifPresent(channelRequestSender -> {
                DefaultChannelRequestSender requestSender = (DefaultChannelRequestSender) channelRequestSender;
                requestSender.onResponse(envelope);
            });
            return;

        }

        // 其他消息透传
        ctx.fireChannelRead(msg);
    }
}