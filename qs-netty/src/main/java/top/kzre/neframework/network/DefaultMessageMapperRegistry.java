package top.kzre.neframework.network;

import java.util.concurrent.ConcurrentHashMap;

public class DefaultMessageMapperRegistry implements MessageMapperRegistry {
    private final ConcurrentHashMap<String, MessageMapper<?, ?>> mappers = new ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    @Override
    public <T, R> MessageMapper<T, R> get(String path) {
        MessageMapper<?, ?> mapper = mappers.get(path);
        if (mapper == null) {
            throw new IllegalArgumentException("No mapper registered for path: " + path);
        }
        return (MessageMapper<T, R>) mapper;
    }

    @Override
    public <T, R> void register(String path, MessageMapper<T, R> mapper) {
        mappers.put(path, mapper);
    }
}