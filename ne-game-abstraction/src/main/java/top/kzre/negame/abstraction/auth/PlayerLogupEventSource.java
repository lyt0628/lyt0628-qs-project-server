package top.kzre.negame.abstraction.auth;

import reactor.core.publisher.Flux;

public interface PlayerLogupEventSource {
    Flux<PlayerLogupEvent> logupEvents();
}
