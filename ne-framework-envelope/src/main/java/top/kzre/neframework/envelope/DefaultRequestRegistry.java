package top.kzre.neframework.envelope;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DefaultRequestRegistry implements RequestRegistry, InternalRequestRegistry {

    private final Map<Integer, RequestExecutor> byMessageType = new ConcurrentHashMap<>();
    private final Map<Class<?>, RequestExecutor> byRequestType = new ConcurrentHashMap<>();

    @Override
    public boolean tryGetExecutor(Class<?> requestType, RequestExecutor[] holder) {
        RequestExecutor executor = byRequestType.get(requestType);
        if (executor != null) {
            holder[0] = executor;
            return false;
        }
        return true;
    }

    @Override
    public boolean tryGetExecutor(int messageType, RequestExecutor[] holder) {
        RequestExecutor executor = byMessageType.get(messageType);
        if (executor != null) {
            holder[0] = executor;
            return true;
        }
        return false;
    }

    @Override
    public <T, R> void register(short messageType, Class<T> requestType, Class<R> responseType, IMessageMapper<T, R> mapper) {
        RequestExecutor executor = new TypedRequestExecutor<>(messageType, null, mapper);
        byMessageType.put((int) messageType, executor);
        byRequestType.put(requestType, executor);
    }

    @Override
    public <T, R> void registerStream(short messageType, Class<T> requestType, Class<R> responseType, IMessageMapper<T, R> mapper) {
        RequestExecutor executor = new TypedRequestExecutor<>(messageType, null, mapper);
        byMessageType.put((int) messageType, executor);
        byRequestType.put(requestType, executor);
    }
}