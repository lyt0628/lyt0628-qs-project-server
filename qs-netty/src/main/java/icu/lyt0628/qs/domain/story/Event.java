package icu.lyt0628.qs.domain.story;

import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.system.StorySystem2;
import reactor.core.publisher.Mono;

import java.util.ArrayList;

public class Event extends StoryLayerBase {
    private final StorySystem2 storySystem;

    public Event(StorySystem2 storySystem) {
        this.storySystem = storySystem;
    }

    @Override
    public Mono<Void> exit(StoryLayerContext context) {
        Entity client = context.getClient();
        String eventId = context.getEventId();
        return super.exit(context)
                // 事件退出的时候，归还所有实体的控制
                .then(storySystem.updateControlEntities(client, eventId, new ArrayList<>()));
    }

    @Override
    public Mono<Boolean> verifyComplete(StoryLayerContext context) {
        return Mono.just(true);
    }
}
