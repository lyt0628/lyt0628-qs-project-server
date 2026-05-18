package top.kzre.neframework.envelope.constant;

import io.netty.util.AttributeKey;
import top.kzre.neframework.envelope.Session;

public class ChannelAttrKeys {
    public static final AttributeKey<Session> SESSION_KEY = AttributeKey.valueOf("SESSION");
}
