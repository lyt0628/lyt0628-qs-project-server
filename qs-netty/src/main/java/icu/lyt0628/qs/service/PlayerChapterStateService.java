package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.player.PlayerChapterState;
import reactor.core.publisher.Mono;

public interface PlayerChapterStateService {
    Mono<PlayerChapterState> getChapterState(String chapterId, String playerId);

}
