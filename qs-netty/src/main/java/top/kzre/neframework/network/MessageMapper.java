package top.kzre.neframework.network;

/**
 * 负责将领域对象与字节数组进行相互转换。
 * 每一个业务消息 path 对应一个独立的 Mapper 实现。
 *
 * @param <T> 领域请求对象的类型
 * @param <R> 领域响应对象的类型
 */
public interface MessageMapper<T, R> {
    /**
     * 将领域请求对象序列化为字节数组（用于填充 Envelope 的 payload）。
     */
    byte[] serializeOutMessage(T data);

    /**
     * 将字节数组（从 Envelope 的 payload 中提取）反序列化为领域响应对象。
     */
    R deserializeInMessage(byte[] body);
}