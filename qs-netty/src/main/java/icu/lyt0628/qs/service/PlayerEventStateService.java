package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.player.PlayerEventState;
import reactor.core.publisher.Mono;

public interface PlayerEventStateService {
    Mono<PlayerEventState> getEventState(String eventId, String playerId);
}
