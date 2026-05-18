package top.kzre.neframework.network;

import io.netty.util.AttributeKey;

public class ChannelAttrKeys {
    private ChannelAttrKeys(){}


    public static final AttributeKey<Session> SESSION = AttributeKey.valueOf("SESSION");

}
