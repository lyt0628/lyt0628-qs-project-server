package top.kzre.neframework.network;

import reactor.core.publisher.Mono;

public class DefaultRequestHandlerDispatcher implements RequestHandlerDispatcher {

    private final DefaultRequestHandlerRegistry registry;

    public DefaultRequestHandlerDispatcher(DefaultRequestHandlerRegistry registry) {
        this.registry = registry;
    }

    @Override
    public Mono<byte[]> dispatch(RequestContext context, byte[] bytes) {
        return registry.getProcessor(context.getPath())
                .map(processor -> processor.process(context, bytes))
                .orElseGet(() -> Mono.error(
                        new IllegalArgumentException("No processor registered for path: " + context.getPath())
                ));
    }
}