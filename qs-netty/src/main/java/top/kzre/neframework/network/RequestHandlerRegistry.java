package top.kzre.neframework.network;

public interface RequestHandlerRegistry {
    <T,R> void register(String path, RequestHandler<T,R> handler, MessageMapper<R, T> mapper);

}
