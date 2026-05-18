package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.story.Chapter;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

public interface ChapterRepo extends ReactiveMongoRepository<Chapter, String> {
    Flux<Chapter> findAllByActId(String actId);  // 通过 actId 查询
}
