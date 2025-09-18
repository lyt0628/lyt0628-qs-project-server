package icu.lyt0628.qs.client;

import io.netty.channel.ChannelHandlerContext;

/**
 * Holder 模式，使用对象而无需关注对象的创建
 */
public interface ConnectionHolder {
    ChannelHandlerContext getChannelHandlerContext();
}
