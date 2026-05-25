package icu.lyt0628.qs.core.service.story;

import icu.lyt0628.qs.model.story.Chapter;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ChapterService {
    Mono<Chapter> getById(String id);

    Flux<Chapter> getAllByActId(String actId);
//    Flux<Chapter> getAllBySourceId(String chapterId);
//    Flux<Pair<String, String>> getEdgesBySourceId(String chapterId);
}
