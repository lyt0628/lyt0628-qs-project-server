package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.player.PlayerChapterState;
import icu.lyt0628.qs.model.player.PlayerEventState;
import icu.lyt0628.qs.repo.ChapterStateRepo;
import icu.lyt0628.qs.repo.EventStateRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class PlayerStoryServiceImpl
        implements PlayerStoryService {
    private final ChapterStateRepo chapterStateRepo;
    private final EventStateRepo eventStateRepo;

    public PlayerStoryServiceImpl(ChapterStateRepo chapterStateRepo, EventStateRepo eventStateRepo) {
        this.chapterStateRepo = chapterStateRepo;
        this.eventStateRepo = eventStateRepo;
    }

    @Override
    public Mono<PlayerChapterState> getCurrentChapterState(String playerId) {
        return null;
    }

    @Override
    public Mono<PlayerChapterState> getChapterState(String playerId, String chapterId) {
        return null;
    }

    @Override
    public Mono<PlayerEventState> getEventState(String playerId, String eventId) {
        return null;
    }
}
