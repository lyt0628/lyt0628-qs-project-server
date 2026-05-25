package icu.lyt0628.qs.core.service.player.story;

import icu.lyt0628.qs.core.domain.story.PlayerEventState;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

/**
 * 故事系统，但是提供的是低级的功能api
 */
public interface PlayerEventStateLifecyclesService {


    Mono<Void> startEventStoryPoint(Entity client, String eventId, String spId);

    Mono<Void> completeEventStoryPoint(Entity client, String eventId, String spId);


    Mono<Void> startEvent(Entity client, String eventId);

    Mono<PlayerEventState> completeEvent(Entity client, String eventId);


}
