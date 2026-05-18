package top.kzre.neframework.network;

import reactor.core.publisher.Mono;

public interface RequestHandlerDispatcher {
    Mono<byte[]> dispatch(RequestContext context, byte[] bytes);
}
