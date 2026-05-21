package icu.lyt0628.qs.core.service.player.story;

import icu.lyt0628.qs.model.player.PlayerStoryContext;
import icu.lyt0628.qs.repo.PlayerStoryContextRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.HashSet;

@Service
public class PlayerStoryContextServiceImpl implements PlayerStoryContextService {

    private final PlayerStoryContextRepo playerStoryContextRepo;

    public PlayerStoryContextServiceImpl(PlayerStoryContextRepo playerStoryContextRepo) {
        this.playerStoryContextRepo = playerStoryContextRepo;
    }

    @Override
    public Mono<PlayerStoryContext> getMainStoryContextByPlayerId(String playerId) {
        return getByStoryIdAndPlayerId("main", playerId);
    }

    @Override
    public Mono<PlayerStoryContext> getByStoryIdAndPlayerId(String storyId, String playerId) {
        return playerStoryContextRepo.findByStoryIdAndPlayerId(storyId, playerId)
                .switchIfEmpty(emptyContext(storyId, playerId));
    }

    @Override
    public Mono<PlayerStoryContext> updateCurrentAct(String storyId, String playerId, String newActId) {
        return getByStoryIdAndPlayerId(storyId, playerId)
                .flatMap(ctx -> {
                    ctx.setCurrentAct(newActId);
                    ctx.setActCompleted(false);
                    ctx.setActiveChapterEvents(new HashMap<>());
                    ctx.setCompletedChapters(new HashSet<>());
                    return save(ctx);
                });
    }

    @Override
    public Mono<PlayerStoryContext> activateChapter(String storyId, String playerId, String chapterId, String eventId) {
        return getByStoryIdAndPlayerId(storyId, playerId)
                .flatMap(ctx -> {
                    if (ctx.getActiveChapterEvents() == null) {
                        ctx.setActiveChapterEvents(new HashMap<>());
                    }
                    ctx.getActiveChapterEvents().put(chapterId, eventId);
                    return save(ctx);
                });
    }

    @Override
    public Mono<PlayerStoryContext> markAsCompleted(String storyId, String playerId) {
        return getByStoryIdAndPlayerId(storyId, playerId)
                .flatMap(ctx -> {
                    ctx.setCompleted(true);
                    return save(ctx);
                });
    }

    @Override
    public Flux<PlayerStoryContext> findAllByPlayerId(String playerId) {
        return playerStoryContextRepo.findAllByPlayerId(playerId);
    }

    /**
     * 保存或更新上下文。
     * 防止重复插入：若传入对象无 id，则先查询是否存在 storyId+playerId 的记录，
     * 若存在则复用其 id 进行更新，否则插入新文档。
     */
    public Mono<PlayerStoryContext> save(PlayerStoryContext context) {
        // 1. 基础校验：id 存在则直接保存（更新），否则必须同时提供 storyId 和 playerId
        if (context.getId() != null && !context.getId().isBlank()) {
            return playerStoryContextRepo.save(context);
        }
        if (context.getStoryId() == null || context.getStoryId().isBlank()) {
            return Mono.error(new IllegalArgumentException("Cannot save PlayerStoryContext: storyId is null or empty"));
        }
        if (context.getPlayerId() == null || context.getPlayerId().isBlank()) {
            return Mono.error(new IllegalArgumentException("Cannot save PlayerStoryContext: playerId is null or empty"));
        }

        // 2. 根据 storyId 和 playerId 查询是否已存在记录
        return playerStoryContextRepo.findByStoryIdAndPlayerId(context.getStoryId(), context.getPlayerId())
                .flatMap(existing -> {
                    // 已存在记录，复用其 id，然后执行更新
                    context.setId(existing.getId());
                    return playerStoryContextRepo.save(context);
                })
                .switchIfEmpty(playerStoryContextRepo.save(context)); // 不存在，直接插入新文档
    }

    public Mono<PlayerStoryContext> markActCompleted(String storyId, String playerId) {
        return getByStoryIdAndPlayerId(storyId, playerId)
                .flatMap(ctx -> {
                    ctx.setActCompleted(true);
                    return save(ctx);
                });
    }

    public Mono<PlayerStoryContext> deactivateChapter(String storyId, String playerId, String chapterId) {
        return getByStoryIdAndPlayerId(storyId, playerId)
                .flatMap(ctx -> {
                    if (ctx.getActiveChapterEvents() != null) {
                        ctx.getActiveChapterEvents().remove(chapterId);
                    }
                    return save(ctx);
                });
    }

    public Mono<PlayerStoryContext> markChapterCompleted(String storyId, String playerId, String chapterId) {
        return getByStoryIdAndPlayerId(storyId, playerId)
                .flatMap(ctx -> {
                    if (ctx.getActiveChapterEvents() != null) {
                        ctx.getActiveChapterEvents().remove(chapterId);
                    }
                    if (ctx.getCompletedChapters() == null) {
                        ctx.setCompletedChapters(new HashSet<>());
                    }
                    ctx.getCompletedChapters().add(chapterId);
                    return save(ctx);
                });
    }

    private Mono<PlayerStoryContext> emptyContext(String storyId, String playerId) {
        PlayerStoryContext ctx = new PlayerStoryContext();
        ctx.setStoryId(storyId);
        ctx.setPlayerId(playerId);
        ctx.setActiveChapterEvents(new HashMap<>());
        ctx.setCompletedChapters(new HashSet<>());
        // 注意：不设置 id，让它为 null，表示这是一个尚未持久化的新对象
        return Mono.just(ctx);
    }

    private Mono<PlayerStoryContext> emptyContext(String playerId) {
        return emptyContext("main", playerId);
    }
}