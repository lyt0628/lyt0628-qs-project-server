package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.player.PlayerActState;
import icu.lyt0628.qs.repo.PlayerActStateRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class PlayerActStateServiceImpl implements PlayerActStateService{
    private final PlayerActStateRepo playerActStateRepo;

    public PlayerActStateServiceImpl(PlayerActStateRepo playerActStateRepo) {
        this.playerActStateRepo = playerActStateRepo;
    }

    @Override
    public Mono<PlayerActState> getActState(String actId, String playerId) {
        return playerActStateRepo.findByActIdAndPlayerId(actId, playerId)
                .switchIfEmpty(createState(emptyState(actId, playerId)));
    }

    private Mono<PlayerActState> createState(PlayerActState state){
        // TODO 检查数据是否合法

        return playerActStateRepo.save(state);
    }

    private PlayerActState emptyState(String actId, String playerId){
        PlayerActState playerActState = new PlayerActState();

        playerActState.setActId(actId);
        playerActState.setPlayerId(playerId);

        return playerActState;
    }
}
