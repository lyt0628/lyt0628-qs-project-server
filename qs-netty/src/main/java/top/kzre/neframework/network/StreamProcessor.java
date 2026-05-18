package top.kzre.neframework.network;

import reactor.core.publisher.Flux;

public interface StreamProcessor {
    Flux<byte[]> process(Flux<byte[]> input, RequestContext context);
}