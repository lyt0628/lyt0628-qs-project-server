package icu.lyt0628.qs.api.dto;

import io.netty.channel.ChannelHandlerContext;


public record HelloAckReq(String connectionID, ChannelHandlerContext channelHandlerContext) {
}
