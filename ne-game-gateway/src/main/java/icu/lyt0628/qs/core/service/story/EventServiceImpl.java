package icu.lyt0628.qs.core.service.story;

import icu.lyt0628.qs.model.story.Event;
import icu.lyt0628.qs.model.story.NoSuchEventException;
import icu.lyt0628.qs.model.story.StoryPoint;
import icu.lyt0628.qs.model.util.Pair;
import icu.lyt0628.qs.repo.EventRepo;
import icu.lyt0628.qs.repo.StoryPointRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class EventServiceImpl implements EventService {
    private final EventRepo eventRepo;
    private final StoryPointRepo storyPointRepo;
    private final StoryPointService storyPointService;


    public EventServiceImpl(EventRepo eventRepo, StoryPointRepo storyPointRepo, StoryPointService storyPointService) {
        this.eventRepo = eventRepo;
        this.storyPointRepo = storyPointRepo;
        this.storyPointService = storyPointService;
    }

    @Override
    public Mono<Event> getById(String eventId) {
        return eventRepo.findById(eventId)
                .switchIfEmpty(Mono.error(new NoSuchEventException(eventId)));
    }

    @Override
    public Flux<Pair<String, String>> getEdgesBySourceId(String eventId) {
        return getAllBySourceId(eventId).flatMap(event -> Flux.fromStream(event.getAdjacentIds().stream()
                .map(target -> Pair.of(event.getId(), target))));
    }

    @Override
    public Flux<Event> getAllBySourceId(String eventId) {
        return eventRepo.findById(eventId)
                .expand(event -> eventRepo.findAllById(event.getAdjacentIds()));
    }

    @Override
    public Mono<String> getRootStoryPointIdByEventId(String eventId) {
        return getById(eventId)
                .map(Event::getStartPointId);
    }

    @Override
    public Flux<StoryPoint> getStoryPointsByEventId(String eventId) {
        return getById(eventId)
                .flatMapMany(event -> storyPointService.getById(event.getStartPointId()) //至少能保证根节点存在
                        .expand(storyPoint -> storyPointRepo.findAllById(storyPoint.getAdjacentIds())));
    }

    @Override
    public Mono<Boolean> isFinalEvent(String id) {
        return getById(id)
                .map(e -> e.getAdjacentIds().isEmpty());
    }
}
