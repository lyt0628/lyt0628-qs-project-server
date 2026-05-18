package top.kzre.neframework.network;

import reactor.core.publisher.Mono;

@FunctionalInterface
public interface RequestProcessor {
    Mono<byte[]> process(RequestContext context, byte[] data);
}
