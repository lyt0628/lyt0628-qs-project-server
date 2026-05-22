package top.kzre.negame.gateway.world.config;

import icu.lyt0628.qs.core.service.player.PlayerCharacterService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.abstraction.util.EntityTaskCoordinatorFactory;
import top.kzre.negame.abstraction.util.progress.ParallelTaskCoordinator;
import top.kzre.negame.abstraction.util.progress.ProgressEvent;
import top.kzre.negame.abstraction.util.progress.Task;
import top.kzre.negame.abstraction.util.progress.TaskProgress;
import top.kzre.negame.game.player.constant.Constants;
import top.kzre.negame.gateway.rpc.WorldGrpcClient;
import top.kzre.negame.gateway.util.ClientEntityUtils;
import top.kzre.negame.gateway.world.component.WorldHolder;
import top.kzre.negame.worldgrpc.proto.WorldEvent;

import java.time.Duration;

@Slf4j
@Configuration
public class LoadWorldTaskConfig {

    private final PlayerCharacterService playerCharacterService;
    private final WorldGrpcClient worldGrpcClient;

    public LoadWorldTaskConfig(PlayerCharacterService playerCharacterService,
                               WorldGrpcClient worldGrpcClient) {
        this.playerCharacterService = playerCharacterService;
        this.worldGrpcClient = worldGrpcClient;
    }

    @Bean("loadWorldTaskCoordinator")
    public EntityTaskCoordinatorFactory loadWorldTaskCoordinator() {
        return entity -> {
            ParallelTaskCoordinator coordinator = new ParallelTaskCoordinator();
            coordinator.addTask(buildCharacterInitTask(entity));
            coordinator.addTask(buildWorldEnterTask(entity));
            return coordinator;
        };
    }

    private Task buildCharacterInitTask(Entity entity) {
        String taskId = "ensure_init_character";
        return new Task(
                taskId,
                "初始化角色",
                1, true, 0, 8.0f,
                () -> ClientEntityUtils.findPlayerId(entity)
                        .map(playerId -> {
                            log.info("Character init task: playerId={}", playerId);
                            return playerCharacterService.getOrCreatePlayerCharacter(playerId, Constants.INIT_CHARACTER_ID)
                                    .flatMapMany(pc -> Flux.just(new TaskProgress(taskId, "角色数据就绪", 1.0f, false)));
                        })
                        .orElse(Flux.just(new TaskProgress(taskId, "玩家状态异常", 0f, true)))
        );
    }

    private Task buildWorldEnterTask(Entity entity) {
        String taskId = "enter_world";
        return new Task(
                taskId, "进入世界", 5,
                true,   // 改为必需：若失败则整个加载流程失败
                10,
                300f,
                () -> resolvePlayerId(entity)
                        .flatMapMany(playerId -> {
                            log.info("World enter task: resolved playerId={}", playerId);
                            return createAndEnterWorld(entity, playerId);
                        })
                        .switchIfEmpty(Flux.just(new TaskProgress(taskId, "玩家ID缺失", 0f, true)))
        );
    }

    private Mono<String> resolvePlayerId(Entity entity) {
        return Mono.justOrEmpty(ClientEntityUtils.findPlayerId(entity))
                .switchIfEmpty(Mono.error(new RuntimeException("玩家ID缺失")));
    }

    private Flux<TaskProgress> createAndEnterWorld(Entity entity, String playerId) {
        return worldGrpcClient.createWorld(playerId)
                .doOnNext(createResp -> log.info("createWorld response: success={}, worldId={}",
                        createResp.getSuccess(), createResp.getWorldId()))
                .flatMapMany(createResp -> {
                    if (!createResp.getSuccess()) {
                        return Flux.just(new TaskProgress("enter_world",
                                "创建世界失败: " + createResp.getError(), 0f, true));
                    }
                    String worldId = createResp.getWorldId();
                    entity.getOrAddComponent(WorldHolder.class, WorldHolder::new).setWorldId(worldId);
                    log.info("Attempting to enter world: worldId={}, playerId={}", worldId, playerId);

                    Flux<WorldEvent> worldStream = worldGrpcClient.enterWorld(worldId, playerId)
                            .doOnSubscribe(s -> log.info("enterWorld stream subscribed for worldId={}", worldId))
                            .doOnError(e -> log.error("enterWorld stream error for worldId={}", worldId, e))
                            .doOnComplete(() -> log.info("enterWorld stream completed for worldId={}", worldId))
                            .share();

                    Mono<WorldEvent> enterSuccess = worldStream.filter(WorldEvent::hasEnterSuccess).next();
                    Mono<WorldEvent> initComplete = worldStream.filter(WorldEvent::hasInitialSpawnComplete).next();

                    return enterSuccess.then(initComplete)
                            .map(event -> new TaskProgress("enter_world", "世界就绪", 1.0f, false))
//                            .timeout(Duration.ofSeconds(10))
                            .flux()
                            .onErrorResume(e -> {
                                log.error("World entry failed for playerId={}, error={}", playerId, e.getMessage());
                                // 销毁已创建的世界
                                worldGrpcClient.destroyWorld(worldId).subscribe();
                                return Mono.just(new TaskProgress("enter_world", "创建大世界失败", 0f, true));
                            });
                });
    }
}