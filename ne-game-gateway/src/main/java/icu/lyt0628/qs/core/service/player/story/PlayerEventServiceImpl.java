package icu.lyt0628.qs.core.service.player.story;

import icu.lyt0628.qs.core.domain.story.StoryRuntime;
import icu.lyt0628.qs.model.player.PlayerEventState;
import icu.lyt0628.qs.repo.PlayerEventStateRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.gateway.util.ClientEntityUtils;

import java.util.List;
import java.util.Optional;

@Service
public class PlayerEventServiceImpl implements PlayerEventService {

    private final PlayerEventStateRepo playerEventStateRepo;
    private final PlayerEventStateLifecyclesService playerEventStateLifecyclesService;

    public PlayerEventServiceImpl(PlayerEventStateRepo playerEventStateRepo, PlayerEventStateLifecyclesService playerEventStateLifecyclesService) {
        this.playerEventStateRepo = playerEventStateRepo;
        this.playerEventStateLifecyclesService = playerEventStateLifecyclesService;
    }

    @Override
    public Mono<PlayerEventState> findEventState(String eventId, String playerId) {
        return playerEventStateRepo.findByEventIdAndPlayerId(eventId, playerId);
    }


    @Override
    public Mono<Void> completeEvent(Entity client, String eventId) {
        Optional<String> playerOpt = ClientEntityUtils.findPlayerId(client);
        if (playerOpt.isEmpty()) {
            return Mono.error(new IllegalStateException());
        }
        String playerId = playerOpt.get();
        return playerEventStateLifecyclesService.completeEvent(client, eventId)
                .flatMap(runtimeState ->
                        completeEvent(eventId, playerId, runtimeState.getHistory()));
    }

    @Override
    public Mono<Boolean> isEventCompleted(String playerId, String eventId) {
        return findEventState(eventId, playerId)
                .map(PlayerEventState::isCompleted)
                .defaultIfEmpty(false);
    }

    @Override
    public Mono<Boolean> isEventActive(String playerId, String eventId) {
        return findEventState(eventId, playerId)
                .map(state -> !state.isCompleted())
                .defaultIfEmpty(false);
    }

    // 创建持久化记录（已完成）
    private Mono<Void> completeEvent(String eventId, String playerId, List<String> history) {
        PlayerEventState persistent = new PlayerEventState();
        persistent.setEventId(eventId);
        persistent.setPlayerId(playerId);
        persistent.setCompleted(true);
        persistent.setHistory(history);
        return playerEventStateRepo.save(persistent).then();
    }


    @Override
    public Mono<Void> resetEvent(Entity client, String eventId) {
        Optional<String> playerOpt = ClientEntityUtils.findPlayerId(client);
        if (playerOpt.isEmpty()) {
            return Mono.error(new IllegalStateException());
        }
        String playerId = playerOpt.get();
        // 清除运行时状态
        StoryRuntime runtime = ClientEntityUtils.getStoryRuntime(client);
        runtime.getEventStateMap().remove(eventId);
        // 删除数据库记录（如果存在）
        return playerEventStateRepo.findByEventIdAndPlayerId(eventId, playerId)
                .flatMap(playerEventStateRepo::delete)
                .onErrorResume(e -> Mono.empty()) // 忽略不存在的错误
                .then();
    }
}