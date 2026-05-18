package icu.lyt0628.qs.core.domain.story;

import reactor.core.publisher.Mono;

public class Chapter extends StoryLayerBase {
    @Override
    public Mono<Boolean> verifyComplete(StoryLayerContext context) {
        return Mono.just(true);
    }
}
