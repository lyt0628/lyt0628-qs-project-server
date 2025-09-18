package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.story.Chapter;
import icu.lyt0628.qs.model.util.Pair;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ChapterService {
    Mono<Chapter> getById(String id);
    Flux<Chapter> getAllBySourceId(String chapterId);
    Flux<Pair<String, String>> getEdgesBySourceId(String chapterId);
}
