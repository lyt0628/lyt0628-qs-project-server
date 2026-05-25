package top.kzre.neframework.envelope;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DefaultRequestHandlerRegistry implements RequestHandlerRegistry {
    private final Map<Integer, RequestHandlerEntry> entries = new ConcurrentHashMap<>();

    /**
     * 注册单次响应处理器
     */
    @Override
    public <TReq, TResp> void register(int messageType,
                                       IServerRequestHandler<TReq, TResp> handler,
                                       IMessageMapper<TResp, TReq> mapper) {
        entries.put(messageType, new RequestHandlerEntry(
                (reqObj, ctx) -> {
                    TReq req = (TReq) reqObj;
                    return handler.handle(req, ctx).map(resp -> (Object) resp);
                },
                respObj -> mapper.serializeOutMessage((TResp) respObj),
                mapper::deserializeInMessage
        ));
    }

    /**
     * 注册流式响应处理器
     */
    @Override
    public <TReq, TResp> void registerStream(int messageType,
                                             IServerStreamRequestHandler<TReq, TResp> handler,
                                             IMessageMapper<TResp, TReq> mapper) {
        entries.put(messageType, new RequestHandlerEntry(
                null,
                respObj -> mapper.serializeOutMessage((TResp) respObj),
                mapper::deserializeInMessage,
                (reqObj, ctx) -> {
                    TReq req = (TReq) reqObj;
                    return handler.handle(req, ctx).map(resp -> (Object) resp);
                }
        ));
    }

    RequestHandlerEntry get(int messageType) {
        return entries.get(messageType);
    }

    @FunctionalInterface
    interface HandleFunction {
        Mono<Object> handle(Object req, RequestContext ctx);
    }

    @FunctionalInterface
    interface StreamHandleFunction {
        Flux<Object> handle(Object req, RequestContext ctx);
    }

    @FunctionalInterface
    interface SerializeFunction {
        byte[] serialize(Object obj);
    }

    @FunctionalInterface
    interface DeserializeFunction {
        Object deserialize(byte[] body);
    }

    static class RequestHandlerEntry {
        final HandleFunction singleHandler;
        final SerializeFunction serialize;
        final DeserializeFunction deserialize;
        final StreamHandleFunction streamHandler;

        RequestHandlerEntry(HandleFunction h, SerializeFunction s, DeserializeFunction d) {
            this.singleHandler = h;
            this.serialize = s;
            this.deserialize = d;
            this.streamHandler = null;
        }

        RequestHandlerEntry(HandleFunction h, SerializeFunction s, DeserializeFunction d, StreamHandleFunction sh) {
            this.singleHandler = h;
            this.serialize = s;
            this.deserialize = d;
            this.streamHandler = sh;
        }
    }
}