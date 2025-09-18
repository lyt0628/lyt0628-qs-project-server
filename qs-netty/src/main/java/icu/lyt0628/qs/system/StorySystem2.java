package icu.lyt0628.qs.system;

import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.domain.story.PlayerEventState;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 故事系统，但是提供的是低级的功能api
 */
public interface StorySystem2 {

    Mono<PlayerEventState> getEventState(Entity client, String eventId);

    /**
     * 更新被故事线控制的实体
     */
    Mono<Void> updateControlEntities(Entity client, String eventId, List<String> entities);

}
