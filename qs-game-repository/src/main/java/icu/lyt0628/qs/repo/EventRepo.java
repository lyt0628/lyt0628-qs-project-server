package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.story.Event;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface EventRepo
        extends ReactiveMongoRepository<Event, String> {
    Mono<Event> findByStartPointId(String rootPointId);

    Flux<Event> findAllByAdjacentIdsContaining(String eventId);

}
