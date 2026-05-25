package icu.lyt0628.qs.core.service.player.story;

import icu.lyt0628.qs.core.service.story.ActService;
import icu.lyt0628.qs.core.service.story.ChapterService;
import icu.lyt0628.qs.model.player.PlayerActState;
import icu.lyt0628.qs.model.player.PlayerChapterState;
import icu.lyt0628.qs.repo.PlayerActStateRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class PlayerActServiceImpl implements PlayerActService {
    private final PlayerActStateRepo playerActStateRepo;
    private final ActService actService;
    private final ChapterService chapterService;
    private final PlayerChapterService playerChapterService;

    public PlayerActServiceImpl(PlayerActStateRepo playerActStateRepo, ActService actService, ChapterService chapterService, PlayerChapterService playerChapterService) {
        this.playerActStateRepo = playerActStateRepo;

        this.actService = actService;
        this.chapterService = chapterService;
        this.playerChapterService = playerChapterService;
    }

    @Override
    public Mono<PlayerActState> getActState(String actId, String playerId) {
        return playerActStateRepo.findByActIdAndPlayerId(actId, playerId)
                .switchIfEmpty(createState(emptyState(actId, playerId)));
    }

    @Override
    public Mono<Void> completeAct(String actId, String playerId) {
        return actService.getById(actId)
                .flatMap(act -> chapterService.getAllByActId(actId)
                        .flatMap(chapter -> playerChapterService.getChapterState(chapter.getId(), playerId))
                        .all(PlayerChapterState::isCompleted)).flatMap(canCompleted -> {
                    if (canCompleted) { // 所有事件都完成了允许幕完成
                        return playerActStateRepo.findByActIdAndPlayerId(actId, playerId)
                                .flatMap(actService -> {
                                    actService.setCompleted(true);
                                    return playerActStateRepo.save(actService);
                                });
                    } else {
                        return Mono.error(new Exception());
                    }
                })
                .then();

    }

    private Mono<PlayerActState> createState(PlayerActState state) {
        // TODO 检查数据是否合法

        return playerActStateRepo.save(state);
    }

    private PlayerActState emptyState(String actId, String playerId) {
        PlayerActState playerActState = new PlayerActState();

        playerActState.setActId(actId);
        playerActState.setPlayerId(playerId);

        return playerActState;
    }
}
