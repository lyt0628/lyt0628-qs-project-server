package icu.lyt0628.qs.core.domain.story;

import icu.lyt0628.qs.core.service.player.story.PlayerEventStateLifecyclesService;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

public class Event extends StoryLayerBase {
    private final PlayerEventStateLifecyclesService storySystem;

    public Event(PlayerEventStateLifecyclesService storySystem) {
        this.storySystem = storySystem;
    }

    @Override
    public Mono<Void> exit(StoryLayerContext context) {
        Entity client = context.getClient();
        String eventId = context.getEventId();
        return super.exit(context);
    }

    @Override
    public Mono<Boolean> verifyComplete(StoryLayerContext context) {
        return Mono.just(true);
    }
}
