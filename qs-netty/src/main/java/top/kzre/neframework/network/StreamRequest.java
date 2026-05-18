package top.kzre.neframework.network;

import reactor.core.publisher.Flux;

public interface StreamRequest<T> {
    Flux<T> getData();

    String getPath();
}
