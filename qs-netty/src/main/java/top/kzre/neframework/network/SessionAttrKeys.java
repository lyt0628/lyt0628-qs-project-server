package top.kzre.neframework.network;


import top.kzre.neframework.core.Entity;
import top.kzre.neframework.util.AttributeKey;

/**
 * 预设的 Session 属性键，避免字符串硬编码。
 */
public final class SessionAttrKeys {

    private SessionAttrKeys() {
        // 工具类，禁止实例化
    }

    /** 请求发送器 (RequestSender) */
    public static final top.kzre.neframework.util.AttributeKey<ChannelRequestSender> REQUEST_SENDER = top.kzre.neframework.util.AttributeKey.valueOf("requestSender");

    public static final AttributeKey<Entity> CLIENT = AttributeKey.valueOf("entity");

}