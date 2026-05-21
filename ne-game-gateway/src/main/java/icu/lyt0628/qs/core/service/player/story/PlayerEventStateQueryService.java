package icu.lyt0628.qs.core.service.player.story;

import icu.lyt0628.qs.core.domain.story.PlayerEventState;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

public interface PlayerEventStateQueryService {
    Mono<PlayerEventState> findEventState(Entity client, String eventId);
}
