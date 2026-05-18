package top.kzre.neframework.network;


import reactor.core.publisher.Flux;

public abstract class MonoToFluxHandler<TIn, TOut> implements StreamHandler<TIn, TOut> {
    protected abstract Flux<TOut> handleMono(TIn request, RequestContext context);

    @Override
    public Flux<TOut> handle(Flux<TIn> input, RequestContext context) {
        return input.next().flatMapMany(r -> handleMono(r, context));
    }
}
