package top.kzre.neframework.network;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public abstract class FluxToMonoHandler<TIn, TOut> implements StreamHandler<TIn, TOut> {
    protected abstract Mono<TOut> handleFlux(Flux<TIn> input, RequestContext context);

    @Override
    public Flux<TOut> handle(Flux<TIn> input, RequestContext context) {
        return handleFlux(input, context).flux();
    }
}