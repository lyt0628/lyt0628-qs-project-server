package icu.lyt0628.qs.core.service.player;

import icu.lyt0628.qs.model.PlayerState;
import icu.lyt0628.qs.model.math.Transform;
import icu.lyt0628.qs.model.story.NoSuchStoryPointException;
import icu.lyt0628.qs.repo.PlayerStateRepo;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class PlayerStateServiceImpl implements PlayerStateService {
    private final PlayerStateRepo playerStateRepo;

    public PlayerStateServiceImpl(PlayerStateRepo playerStateRepo) {
        this.playerStateRepo = playerStateRepo;
    }

    @Override
    public Mono<Transform> getPlayerTransform(String playerId) {
        return playerStateRepo.findById(playerId)
                .switchIfEmpty(Mono.error(new NoSuchStoryPointException(playerId)))
                .map(PlayerState::getTransform);
    }
}
