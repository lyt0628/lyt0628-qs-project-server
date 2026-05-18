package top.kzre.neframework.network;

// Java
public interface MessageMapperRegistry {
    <T, R> MessageMapper<T, R> get(String path);
    <T, R> void register(String path, MessageMapper<T, R> mapper);
}