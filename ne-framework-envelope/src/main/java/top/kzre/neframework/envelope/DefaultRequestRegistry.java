package top.kzre.neframework.envelope;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DefaultRequestRegistry implements RequestRegistry, InternalRequestRegistry {

    private final Map<Integer, DefaultRequestEntry> byMessageType = new ConcurrentHashMap<>();
    private final Map<Class<?>, DefaultRequestEntry> byRequestType = new ConcurrentHashMap<>();

    @Override
    public RequestEntry getRegistration(Class<?> requestType) {
        return byRequestType.get(requestType);
    }

    @Override
    public <T, R> void register(short messageType, Class<T> requestType, Class<R> responseType, IMessageMapper<T, R> mapper) {
        DefaultRequestEntry entry = new DefaultRequestEntry();
        entry.setStream(false);
        entry.setMessageType(messageType);
        entry.setRequestType(requestType);
        entry.setResponseType(responseType);
        entry.setMapper(adaptMapper(mapper));

        byMessageType.put((int) messageType, entry);
        byRequestType.put(requestType, entry);
    }

    @Override
    public <T, R> void registerStream(short messageType, Class<T> requestType, Class<R> responseType, IMessageMapper<T, R> mapper) {
        DefaultRequestEntry entry = new DefaultRequestEntry();
        entry.setStream(true);
        entry.setMessageType(messageType);
        entry.setRequestType(requestType);
        entry.setResponseType(responseType);
        entry.setMapper(adaptMapper(mapper));

        byMessageType.put((int) messageType, entry);
        byRequestType.put(requestType, entry);
    }

    // 实现 InternalRequestRegistry

//    @Override
    public RequestEntry getRegistration(int messageType) {
        return byMessageType.get(messageType);
    }

    // ---------- 适配工具 ----------
    private static <T, R> InternalMessageMapper adaptMapper(IMessageMapper<T, R> mapper) {
        return new InternalMessageMapper() {
            @Override
            public byte[] serializeOutMessage(Object request) {
                @SuppressWarnings("unchecked")
                T typed = (T) request;
                return mapper.serializeOutMessage(typed);
            }

            @Override
            public Object deserializeInMessage(byte[] body) {
                return mapper.deserializeInMessage(body);
            }
        };
    }

    // 内部条目（你原有定义，调整字段命名）
    @lombok.Data
    private static class DefaultRequestEntry implements RequestEntry {
        private boolean stream;
        private int messageType;
        private Class<?> requestType;
        private Class<?> responseType;
        private InternalMessageMapper mapper;
    }
}