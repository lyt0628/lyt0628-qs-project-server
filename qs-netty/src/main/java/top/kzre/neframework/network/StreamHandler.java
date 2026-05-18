package top.kzre.neframework.network;

import reactor.core.publisher.Flux;

public interface StreamHandler<TIn, TOut> {
    Flux<TOut> handle(Flux<TIn> input, RequestContext context);

}
