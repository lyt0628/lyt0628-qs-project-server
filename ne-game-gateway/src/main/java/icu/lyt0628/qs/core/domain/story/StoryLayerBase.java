package icu.lyt0628.qs.core.domain.story;


import reactor.core.publisher.Mono;

public abstract class StoryLayerBase implements StoryLayer {
    @Override
    public Mono<Void> entry(StoryLayerContext context) {
        return Mono.empty();
    }

    @Override
    public Mono<Void> exit(StoryLayerContext context) {
        return Mono.empty();
    }

}
