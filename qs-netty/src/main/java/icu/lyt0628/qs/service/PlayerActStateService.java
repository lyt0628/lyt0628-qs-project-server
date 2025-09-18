package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.player.PlayerActState;
import reactor.core.publisher.Mono;

public interface PlayerActStateService {
    Mono<PlayerActState> getActState(String actId, String playerId);
}
