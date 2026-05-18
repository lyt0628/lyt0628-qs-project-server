package icu.lyt0628.qs.core.client.spawn;

import icu.lyt0628.qs.core.service.player.PlayerStateService;
import icu.lyt0628.qs.model.constant.Constants;
import icu.lyt0628.qs.model.constant.EntityTypes;
import icu.lyt0628.qs.util.ModelUtils;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;


import java.util.List;

@Component
@Scope("prototype")
public class PlayerSpawnSource implements SpawnSource {
    private final PlayerStateService playerStateService;

    public PlayerSpawnSource(PlayerStateService playerStateService) {
        this.playerStateService = playerStateService;
    }

    @Override
    public Mono<SpawnResult> query(SpawnContext ctx) {

        // 查询玩家初始位置，生成玩家角色生成任务
        return playerStateService.getPlayerTransform(Constants.PLAYER_ID_LYT0628)
                .map(transform -> {
                    SpawnTask task = new DefaultSpawnTask(
                            Constants.PLAYER_ENTITY_ID,
                            Constants.PLAYER_ID_LYT0628,
                            "Player_Samurai",
                            ModelUtils.convert(transform.getPos()),
                            ModelUtils.convert(transform.getRot()),
                            EntityTypes.PLAYER_CHARACTER);
                    return List.of(task);
                })
                .map(tasks -> (SpawnResult)new SpawnResult(tasks, List.of()))
                .defaultIfEmpty(new SpawnResult(List.of(), List.of()));
    }

    @Override
    public boolean isDirty(SpawnContext context) {
        return false;
    }
}