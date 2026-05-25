package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.story.GameStory;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface GameStoryRepo
        extends ReactiveCrudRepository<GameStory, String> {
}
