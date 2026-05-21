package icu.lyt0628.qs.core.service.story;


import icu.lyt0628.qs.model.story.GameStory;
import icu.lyt0628.qs.model.story.NoSuchGameStoryException;
import icu.lyt0628.qs.repo.GameStoryRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
public class GameStoryServiceImpl implements GameStoryService {

    private final GameStoryRepo storyRepo;

    public GameStoryServiceImpl(GameStoryRepo storyRepo) {
        this.storyRepo = storyRepo;
    }

    @Override
    public Flux<GameStory> getAllStories() {
        return storyRepo.findAll();
    }

    @Override
    public Mono<GameStory> getById(String id) {
        return storyRepo.findById(id)
                .switchIfEmpty(Mono.error(new NoSuchGameStoryException(id)));
    }
}
