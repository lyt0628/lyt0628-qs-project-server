package top.kzre.negame.gateway.util;

import icu.lyt0628.qs.core.ComponentBase;
import io.netty.channel.ChannelHandlerContext;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ConnectionHolder extends ComponentBase {
    private ChannelHandlerContext channelHandlerContext;
}
