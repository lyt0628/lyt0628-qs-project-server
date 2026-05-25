package icu.lyt0628.qs.api.event_ack;

import reactor.core.publisher.Mono;

public interface GameEventFacade {

    @Deprecated
        // TODO 应该使用下方的 monad
    <T, R> Mono<R> send(Mono<GameEvent<T, R>> request);


    /**
     * 向客户端发送事件
     */
    default <T, R> Mono<R> send(GameEvent<T, R> event) {
        return send(Mono.just(event));
    }
}

