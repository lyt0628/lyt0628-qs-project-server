package top.kzre.neframework.envelope;

import java.util.Objects;

public interface InternalMessageMapper {
    /** 将请求对象序列化为字节数组 */
    byte[] serializeOutMessage(Object request);
    /** 将字节数组反序列化为响应对象 */
    Object deserializeInMessage(byte[] body);
}
