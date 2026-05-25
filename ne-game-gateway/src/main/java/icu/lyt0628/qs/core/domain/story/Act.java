package icu.lyt0628.qs.core.domain.story;

import icu.lyt0628.qs.repo.PlayerActStateRepo;
import icu.lyt0628.qs.repo.PlayerStoryContextRepo;
import icu.lyt0628.qs.repo.PlayerStoryStateRepo;
import reactor.core.publisher.Mono;

/**
 * 故事层级的责任就是把记录持久化到数据库
 */
public class Act extends StoryLayerBase {
    private final PlayerStoryStateRepo playerStoryStateRepo;
    private final PlayerActStateRepo playerActStateRepo;
    private final PlayerStoryContextRepo playerStoryContextRepo;

    public Act(PlayerStoryStateRepo playerStoryState, PlayerActStateRepo playerActStateRepo, PlayerStoryContextRepo playerStoryContextRepo) {
        this.playerStoryStateRepo = playerStoryState;
        this.playerActStateRepo = playerActStateRepo;
        this.playerStoryContextRepo = playerStoryContextRepo;
    }

    // 退出和进入是同时发生的，但是客户端只请求退出，指针就会知道下一位了
    // 存在前一幕完成，后一幕还未开始的情况
    @Override
    public Mono<Void> exit(StoryLayerContext context) {
        return Mono.empty();

        // 持久化历史记录，然后更新玩家进度
//        String storyId = context.getStoryId();
//        String actId = context.getActId();
//        String playerId = context.getPlayerId();
//        playerActStateRepo.findByActIdAndPlayerId(actId, playerId)
//                .flatMap(state -> {
//                    state.getHistory().add(actId);
//                    return playerActStateRepo.save(state);
//                })
//                // 将 act 进度指向 下一个章节，用哨兵指示完成，哨兵不能是 空
//                .then(playerStoryContextRepo.findByStoryIdAndPlayerId(storyId, playerId)
//                        .flatMap(storyContext -> {
//                            // 获取下一个要执行的章节，基于 Condition
//
//                            // TODO runtime 去监听可能造成事件状态发生改变的事件，
//                            storyContext.setCurrentAct(Constants.LATEST);
//                        }));
    }

    /**
     * 考虑统一处理，逻辑上置于 exit 头部
     *
     * @param context
     * @return
     */
    @Override
    public Mono<Boolean> verifyComplete(StoryLayerContext context) {
        return Mono.just(true);
    }
}
