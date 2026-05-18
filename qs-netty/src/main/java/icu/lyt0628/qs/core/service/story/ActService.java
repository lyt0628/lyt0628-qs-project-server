package icu.lyt0628.qs.core.service.story;

import icu.lyt0628.qs.model.story.Act;
import reactor.core.publisher.Mono;

public interface ActService {
    Mono<Act> getById(String id);
}
