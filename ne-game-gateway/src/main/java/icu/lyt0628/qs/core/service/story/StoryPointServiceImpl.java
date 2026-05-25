package icu.lyt0628.qs.core.service.story;

import icu.lyt0628.qs.model.story.NoSuchStoryPointException;
import icu.lyt0628.qs.model.story.StoryPoint;
import icu.lyt0628.qs.repo.StoryPointRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class StoryPointServiceImpl implements StoryPointService {
    private final StoryPointRepo storyPointRepo;

    public StoryPointServiceImpl(StoryPointRepo storyPointRepo) {
        this.storyPointRepo = storyPointRepo;
    }

    @Override
    public Mono<StoryPoint> getById(String id) {
        return storyPointRepo.findById(id)
                .switchIfEmpty(Mono.error(new NoSuchStoryPointException(id)));
    }
}
