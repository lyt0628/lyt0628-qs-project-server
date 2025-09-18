package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.player.PlayerStoryContext;
import icu.lyt0628.qs.repo.PlayerStoryContextRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class PlayerStoryContextServiceImpl implements PlayerStoryContextService{
    private final PlayerStoryContextRepo playerStoryContextRepo;
    private final ChapterService chapterService;

    public PlayerStoryContextServiceImpl(PlayerStoryContextRepo playerStoryContextRepo, ChapterService chapterService) {
        this.playerStoryContextRepo = playerStoryContextRepo;
        this.chapterService = chapterService;
    }

    @Override
    public Mono<PlayerStoryContext> getByPlayerId(String playerId) {
        return playerStoryContextRepo.findByPlayerId(playerId)
                .switchIfEmpty(emptyContext(playerId));
    }

    @Override
    public Mono<PlayerStoryContext> getByStoryIdAndPlayerId(String storyId, String playerId) {
        return playerStoryContextRepo.findByStoryIdAndPlayerId(storyId, playerId)
                .switchIfEmpty(emptyContext(storyId, playerId));
    }

    private Mono<PlayerStoryContext> emptyContext(String storyId, String playerId){
        PlayerStoryContext result = new PlayerStoryContext();
        result.setPlayerId(playerId);
        result.setStoryId(storyId);
        // 进度都为 null 表示从头开始, 外部子级补充下一个层级缺失实数据
        return Mono.just(result);
    }

    private Mono<PlayerStoryContext> emptyContext(String playerId){
        PlayerStoryContext result = new PlayerStoryContext();
        result.setPlayerId(playerId);
        // 进度都为 null 表示从头开始
        return Mono.just(result);
    }
}
