package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.player.PlayerChapterState;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;


public interface ChapterStateRepo
        extends ReactiveMongoRepository<PlayerChapterState, Long> {
}
