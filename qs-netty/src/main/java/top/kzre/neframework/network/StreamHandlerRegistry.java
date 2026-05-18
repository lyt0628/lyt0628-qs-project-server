package top.kzre.neframework.network;

public interface StreamHandlerRegistry {
    <TIn, TOut> void register(String path, MessageMapper<TOut, TIn> mapper, StreamHandler<TIn, TOut> handler);


}