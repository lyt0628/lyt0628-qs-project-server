package top.kzre.neframework.envelope;

/**
 * 消息映射器，负责业务对象与字节数组的互相转换。
 *
 * @param <TReq>  请求对象类型
 * @param <TResp> 响应对象类型
 */
public interface IMessageMapper<TReq, TResp> {
    /**
     * 将请求对象序列化为字节数组
     */
    byte[] serializeOutMessage(TReq message);

    /**
     * 将字节数组反序列化为响应对象
     */
    TResp deserializeInMessage(byte[] body);
}