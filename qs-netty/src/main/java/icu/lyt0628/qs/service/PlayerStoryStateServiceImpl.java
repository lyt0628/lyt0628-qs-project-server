package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.player.PlayerStoryState;
import icu.lyt0628.qs.model.story.EmptyGameStoryException;
import icu.lyt0628.qs.repo.PlayerStoryStateRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class PlayerStoryStateServiceImpl implements PlayerStoryStateService{
    private final GameStoryService storyService;
    private final PlayerStoryStateRepo playerStoryStateRepo;

    public PlayerStoryStateServiceImpl(GameStoryService storyService, PlayerStoryStateRepo playerStoryStateRepo) {
        this.storyService = storyService;

        this.playerStoryStateRepo = playerStoryStateRepo;
    }

    @Override
    public Mono<PlayerStoryState> getStoryState(String storyId, String playerId) {
        return playerStoryStateRepo.findByStoryIdAndPlayerId(storyId, playerId)
                .switchIfEmpty(createPlayerStoryState(emptyState(storyId, playerId)));
    }


    private Mono<PlayerStoryState> createPlayerStoryState(Mono<PlayerStoryState> storyState){
        // TODO 检查故事和玩家是否存在
        return storyState.flatMap(playerStoryStateRepo::save);
    }

    private Mono<PlayerStoryState> emptyState(String storyId, String playerId){
        return Mono.defer(()->{
            PlayerStoryState storyState = new PlayerStoryState();
            storyState.setPlayerId(storyId);
            storyState.setPlayerId(playerId);

            // 获取第一幕id
            return storyService.getById(storyId)
                    .flatMap(story->{
                        List<String> actIds = story.getActIds();
                        if (actIds.isEmpty()) {
                            // 运行时，遇到不完整的结构需要报错
                            return Mono.error(new EmptyGameStoryException(storyId));
                        } else {
                            storyState.setCurrent(actIds.getFirst());
                        }
                        return Mono.just(storyState);
                    });
        });

    }
}
