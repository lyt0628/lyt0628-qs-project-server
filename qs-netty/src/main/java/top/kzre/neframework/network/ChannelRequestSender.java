package top.kzre.neframework.network;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ChannelRequestSender {
    <T, R> Mono<R> request(Request<T> request);

    // ==================== 单请求 → 流响应 ====================
    <T, R> Flux<R> requestStream(Request<T> request);

    // ==================== 双向流 ====================
    <T, R> Flux<R> requestStream(StreamRequest<T> streamRequest);
}