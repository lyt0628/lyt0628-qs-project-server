package top.kzre.negame.world.config;

import top.kzre.negame.world.spawn.SpawnService;
import icu.lyt0628.qs.core.service.player.PlayerCharacterService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Flux;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.abstraction.util.EntityTaskCoordinatorFactory;
import top.kzre.negame.abstraction.util.progress.*;
import top.kzre.negame.game.player.constant.Constants;
import top.kzre.negame.gateway.util.ClientEntityUtils;


@Configuration
public class LoadWorldTaskConfig {

    private final PlayerCharacterService playerCharacterService;

    public LoadWorldTaskConfig(PlayerCharacterService playerCharacterService) {
        this.playerCharacterService = playerCharacterService;

    }

    @Bean("loadWorldTaskCoordinator")
    public EntityTaskCoordinatorFactory loadWorldTaskCoordinator() {
        return entity -> {
            ParallelTaskCoordinator coordinator = new ParallelTaskCoordinator();
            coordinator.addTask(buildCharacterInitTask(entity));
            coordinator.addTask(buildSpawnFlushTask(entity));
            return coordinator;
        };
    }

    /**
     * 构建“初始化默认角色”任务（必需）。
     */
    private Task buildCharacterInitTask(Entity entity) {
        String taskId = "ensure_init_character";
        return new Task(
                taskId,
                "初始化角色",
                1,
                true,
                0,
                8.0f,
                () -> ClientEntityUtils.findPlayerId(entity)
                        .map(playerId ->
                        playerCharacterService.getOrCreatePlayerCharacter(playerId, Constants.INIT_CHARACTER_ID)
                                .flatMapMany(pc ->
                                        Flux.just(new TaskProgress(taskId, "角色数据就绪", 1.0f, false)))
                ).orElse(Flux.just(new TaskProgress(taskId, "玩家状态异常", 0f, true)))

        );
    }

    /**
     * 构建“刷新大世界”任务（非必需，失败可跳过）。
     */
    private Task buildSpawnFlushTask(Entity entity) {
        String taskId = "flush_world";
        return new Task(
                taskId,
                "刷新大世界",
                5,
                true,
                1,
                300f, // 5 分钟内加载完成
                () -> {
                    SpawnService spawnService = entity.requireComponent(SpawnService.class);
                    return spawnService.flush()
                            .thenMany(Flux.just(new TaskProgress(taskId, "世界刷新完成", 1.0f, false)));
                }
        );
    }
}