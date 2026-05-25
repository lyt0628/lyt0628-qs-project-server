package icu.lyt0628.qs.core.service.story;

import icu.lyt0628.qs.model.story.Act;
import icu.lyt0628.qs.model.story.NoSuchActException;
import icu.lyt0628.qs.repo.ActRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class ActServiceImpl implements ActService {
    private final ActRepo actRepo;
    private final ChapterService chapterService;

    public ActServiceImpl(ActRepo actRepo, ChapterService chapterService) {
        this.actRepo = actRepo;
        this.chapterService = chapterService;
    }

    @Override
    public Mono<Act> getById(String id) {
        return actRepo.findById(id)
                .switchIfEmpty(Mono.error(new NoSuchActException(id)));
    }


}
