package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.player.PlayerStoryContext;
import reactor.core.publisher.Mono;

public interface PlayerStoryContextService {
    Mono<PlayerStoryContext> getByPlayerId(String playerId);
    Mono<PlayerStoryContext> getByStoryIdAndPlayerId(String storyId, String playerId);
}
