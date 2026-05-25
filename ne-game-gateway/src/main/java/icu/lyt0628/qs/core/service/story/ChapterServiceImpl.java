package icu.lyt0628.qs.core.service.story;

import icu.lyt0628.qs.model.story.Chapter;
import icu.lyt0628.qs.model.story.NoSuchChapterException;
import icu.lyt0628.qs.repo.ChapterRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class ChapterServiceImpl implements ChapterService {
    private final ChapterRepo chapterRepo;

    public ChapterServiceImpl(ChapterRepo chapterRepo, EventService eventService) {
        this.chapterRepo = chapterRepo;
    }

    @Override
    public Mono<Chapter> getById(String id) {
        return chapterRepo.findById(id)
                .switchIfEmpty(Mono.error(new NoSuchChapterException(id)));
    }

    @Override
    public Flux<Chapter> getAllByActId(String actId) {
        return chapterRepo.findAllByActId(actId);
    }

//    @Override
//    public Flux<Chapter> getAllBySourceId(String chapterId) {
//        return getById(chapterId)
//                .expand(event -> chapterRepo.findAllById(event.getAdjacentIds()));
//    }

//
//    @Override
//    public Flux<Pair<String, String>> getEdgesBySourceId(String chapterId) {
//        return getAllBySourceId(chapterId).flatMap(event -> Flux.fromStream(event.getAdjacentIds().stream()
//                .map(target->Pair.of(event.getId(), target))));
//    }

}
