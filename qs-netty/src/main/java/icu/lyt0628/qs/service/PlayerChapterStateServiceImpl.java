package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.player.PlayerChapterState;
import icu.lyt0628.qs.repo.PlayerChapterStateRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class PlayerChapterStateServiceImpl implements PlayerChapterStateService{
    private final PlayerChapterStateRepo playerChapterStateRepo;

    public PlayerChapterStateServiceImpl(PlayerChapterStateRepo playerChapterStateRepo) {
        this.playerChapterStateRepo = playerChapterStateRepo;
    }

    @Override
    public Mono<PlayerChapterState> getChapterState(String chapterId, String playerId) {
        return playerChapterStateRepo.findByChapterIdAndPlayerId(chapterId, playerId)
                .switchIfEmpty(createChapterState(emptyState(chapterId, playerId)));
    }

    private Mono<PlayerChapterState> createChapterState(PlayerChapterState state){
        return playerChapterStateRepo.save(state);
    }

    private PlayerChapterState emptyState(String chapterId, String playerId){
        PlayerChapterState state = new PlayerChapterState();
        state.setChapterId(chapterId);
        state.setPlayerId(playerId);

        return state;
    }
}
