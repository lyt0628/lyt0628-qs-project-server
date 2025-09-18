package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.player.PlayerEventState;
import icu.lyt0628.qs.repo.PlayerEventStateRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class PlayerEventStateServiceImpl implements PlayerEventStateService {
    private final PlayerEventStateRepo playerEventStateRepo;

    public PlayerEventStateServiceImpl(PlayerEventStateRepo playerEventStateRepo) {
        this.playerEventStateRepo = playerEventStateRepo;
    }

    @Override
    public Mono<PlayerEventState> getEventState(String eventId, String playerId) {
        return playerEventStateRepo.findByEventIdAndPlayerId(eventId, playerId)
                .switchIfEmpty(createEventState(emptyState(eventId, playerId)));
    }

    private Mono<PlayerEventState> createEventState(PlayerEventState state){
        // TODO 检查数据合法性

        return playerEventStateRepo.save(state);
    }

    private PlayerEventState emptyState(String eventId, String playerId){
        PlayerEventState state = new PlayerEventState();
        state.setEventId(eventId);
        state.setPlayerId(playerId);

        return state;
    }
}
