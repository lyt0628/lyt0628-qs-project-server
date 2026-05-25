package icu.lyt0628.qs.core.service.player.story;

import icu.lyt0628.qs.core.domain.story.PlayerEventState;
import icu.lyt0628.qs.core.domain.story.StoryRuntime;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.gateway.util.ClientEntityUtils;

import java.util.Map;

@Service
public class PlayerEventStateQueryServiceImpl implements PlayerEventStateQueryService {
    @Override
    public Mono<PlayerEventState> findEventState(Entity client, String eventId) {
        StoryRuntime storyRuntime = ClientEntityUtils.getStoryRuntime(client);
        Map<String, PlayerEventState> eventStateMap = storyRuntime.getEventStateMap();
        PlayerEventState existing = eventStateMap.get(eventId);
        if (existing == null) {
            return Mono.empty();
        } else {
            return Mono.just(existing);
        }
    }


}
