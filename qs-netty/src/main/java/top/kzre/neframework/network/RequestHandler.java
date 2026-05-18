package top.kzre.neframework.network;

import reactor.core.publisher.Mono;

public interface RequestHandler<T, R> {
    Mono<R> handle(T msg, RequestContext context);
}
