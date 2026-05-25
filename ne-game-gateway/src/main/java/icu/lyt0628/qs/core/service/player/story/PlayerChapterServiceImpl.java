package icu.lyt0628.qs.core.service.player.story;

import icu.lyt0628.qs.model.player.PlayerChapterState;
import icu.lyt0628.qs.repo.ChapterRepo;
import icu.lyt0628.qs.repo.PlayerChapterStateRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Objects;

@Service
public class PlayerChapterServiceImpl implements PlayerChapterService {
    private final PlayerChapterStateRepo playerChapterStateRepo;
    private final ChapterRepo chapterRepo;

    public PlayerChapterServiceImpl(PlayerChapterStateRepo playerChapterStateRepo, ChapterRepo chapterRepo) {
        this.playerChapterStateRepo = playerChapterStateRepo;
        this.chapterRepo = chapterRepo;
    }

    @Override
    public Mono<PlayerChapterState> getChapterState(String chapterId, String playerId) {
        return playerChapterStateRepo.findByChapterIdAndPlayerId(chapterId, playerId)
                .switchIfEmpty(createChapterState(emptyState(chapterId, playerId)));
    }

    @Override
    public Mono<Void> startChapterEvent(String chapterId, String playerId, String eventId) {
        return getChapterState(chapterId, playerId)
                .flatMap(state -> {
                    state.setCurrent(eventId);
                    return playerChapterStateRepo.save(state);
                })
                .then();
    }

    @Override
    public Mono<Void> completeChapterEvent(String chapterId, String playerId, String eventId) {
        return getChapterState(chapterId, playerId)
                .flatMap(state -> {
                    String current = state.getCurrent();
                    assert Objects.equals(current, eventId);
                    state.getHistory().add(current);
                    return playerChapterStateRepo.save(state);
                })
                .then();
    }

    @Override
    public Mono<Void> completeChapter(String chapterId, String playerId) {
        return getChapterState(chapterId, playerId)
                .flatMap(chapterState -> {
                    chapterState.setCompleted(true);
                    return playerChapterStateRepo.save(chapterState);
                })
                .then();
    }

    @Override
    public Mono<Boolean> isChapterCompleted(String playerId, String chapterId) {
        return getChapterState(chapterId, playerId)
                .map(PlayerChapterState::isCompleted);
    }


    private Mono<PlayerChapterState> createChapterState(PlayerChapterState state) {
        return playerChapterStateRepo.save(state);
    }

    private PlayerChapterState emptyState(String chapterId, String playerId) {
        PlayerChapterState state = new PlayerChapterState();
        state.setChapterId(chapterId);
        state.setPlayerId(playerId);

        return state;
    }
}
