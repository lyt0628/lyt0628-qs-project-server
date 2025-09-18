package icu.lyt0628.qs.api.event_ack;

import reactor.core.publisher.Mono;

public interface GameEventFacade {
   <T, R> Mono<R> request(Mono<GameEvent<T, R>> request);
}
