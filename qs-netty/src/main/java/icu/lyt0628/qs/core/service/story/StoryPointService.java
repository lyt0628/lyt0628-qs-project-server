package icu.lyt0628.qs.core.service.story;

import icu.lyt0628.qs.model.story.StoryPoint;
import reactor.core.publisher.Mono;

public interface StoryPointService {
    Mono<StoryPoint> getById(String id);
}
