package top.kzre.neframework.envelope;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface RegisteredRequestSender {
    <T> Mono<T> send(Object request);

    <T> Flux<T> SendStream(Object request);
}
