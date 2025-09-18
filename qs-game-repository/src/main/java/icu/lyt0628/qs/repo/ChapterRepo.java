package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.story.Chapter;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface ChapterRepo
    extends ReactiveMongoRepository<Chapter, String> {
}
