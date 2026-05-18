package top.kzre.neframework.envelope;

public interface RequestRegistry {
    /**
     * 注册一个请求-单响应处理器。
     * @param messageType  消息类型编号
     * @param requestType  请求类型的 Class
     * @param responseType 响应类型的 Class
     * @param mapper       消息序列化/反序列化器
     */
    <T, R> void register(short messageType, Class<T> requestType, Class<R> responseType, IMessageMapper<T, R> mapper);

    /**
     * 注册一个请求-流响应处理器。
     */
    <T, R> void registerStream(short messageType, Class<T> requestType, Class<R> responseType, IMessageMapper<T, R> mapper);

    /** 根据请求类型获取注册项（内部使用） */
    RequestEntry getRegistration(Class<?> requestType);
}