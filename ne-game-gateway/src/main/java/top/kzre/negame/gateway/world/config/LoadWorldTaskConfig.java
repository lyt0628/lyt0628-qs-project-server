package top.kzre.negame.gateway.world.config;

import icu.lyt0628.qs.core.service.player.PlayerCharacterService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.envelope.PushStream;
import top.kzre.negame.abstraction.util.EntityTaskCoordinatorFactory;
import top.kzre.negame.abstraction.util.progress.ParallelTaskCoordinator;
import top.kzre.negame.abstraction.util.progress.Task;
import top.kzre.negame.abstraction.util.progress.TaskProgress;
import top.kzre.negame.game.player.constant.Constants;
import top.kzre.negame.gateway.rpc.WorldGrpcClient;
import top.kzre.negame.gateway.util.ClientEntityUtils;
import top.kzre.negame.gateway.util.SessionHolder;
import top.kzre.negame.gateway.world.component.WorldHolder;
import top.kzre.negame.gateway.world.util.WorldEventConverter;
import top.kzre.negame.messages.MessageType;
import top.kzre.negame.worldgrpc.proto.WorldEvent;

/**
 * 加载大世界需要完成的任务定义.
 *
 * @author Kzre(Chen - hui - xiang)
 */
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
                taskId, "进入世界",
                5,
                true,   // 改为必需：若失败则整个加载流程失败
                0,
                60f * 5, // 最多加载 5 分钟
                // TODO FIX 世界创建重入问题，现在暂且用防御代码解决了
                () -> resolvePlayerId(entity)
                        .flatMapMany(playerId -> {
                            log.info("World enter task: resolved playerId={}", playerId);
                            return createAndEnterWorld(entity, playerId);
                        })
                        .doOnComplete(() -> log.info("enter world task complete."))
                        .switchIfEmpty(Flux.just(new TaskProgress(taskId, "玩家ID缺失", 0f, true)))
        );
    }

    private Mono<String> resolvePlayerId(Entity entity) {
        return Mono.justOrEmpty(ClientEntityUtils.findPlayerId(entity))
                .switchIfEmpty(Mono.error(new RuntimeException("玩家ID缺失")));
    }

    private Flux<TaskProgress> createAndEnterWorld(Entity entity, String playerId) {
        WorldHolder holder = entity.getOrAddComponent(WorldHolder.class, WorldHolder::new);
        // 防止重入
        if (holder.getWorldId() != null && !holder.getWorldId().isBlank()) {
            log.info("World already created for player {}, worldId={}, reusing", playerId, holder.getWorldId());
            Flux<WorldEvent> worldStream = holder.getWorldEventStream();
            if (worldStream == null) {
                return Flux.error(new IllegalStateException("World event stream lost"));
            }
            // 直接等待初始完成事件（因为世界可能已经生成）
            Mono<WorldEvent> enterSuccess = worldStream.filter(WorldEvent::hasEnterSuccess).next();
            Mono<WorldEvent> initComplete = worldStream.filter(WorldEvent::hasInitialSpawnComplete).next();
            return enterSuccess.then(initComplete)
                    .map(event -> new TaskProgress("enter_world", "世界就绪", 1.0f, false))
                    .flux()
                    .onErrorResume(e -> {
                        log.error("World entry failed on reuse for playerId={}, error={}", playerId, e.getMessage());
                        worldGrpcClient.destroyWorld(holder.getWorldId()).subscribe();
                        return Mono.just(new TaskProgress("enter_world", "创建大世界失败", 0f, true));
                    });
        }

        return worldGrpcClient.createWorld(playerId)
                .doOnNext(createResp -> log.info("createWorld response: success={}, worldId={}",
                        createResp.getSuccess(), createResp.getWorldId()))
                .flatMapMany(createResp -> {
                    if (!createResp.getSuccess()) {
                        return Flux.just(new TaskProgress("enter_world",
                                "创建世界失败: " + createResp.getError(), 0f, true));
                    }
                    String worldId = createResp.getWorldId();

                    holder.setWorldId(worldId);

                    Flux<WorldEvent> worldStream = worldGrpcClient.enterWorld(worldId, playerId)
                            .doOnSubscribe(s -> log.info("enterWorld stream subscribed for worldId={}", worldId))
                            .doOnError(e -> log.error("enterWorld stream error for worldId={}", worldId, e))
                            .doOnComplete(() -> log.info("enterWorld stream completed for worldId={}", worldId))
                            .share();

                    // 保存事件流（后续 IN_WORLD 状态动作会继续订阅）
                    holder.setWorldEventStream(worldStream);

                    // ★ 立即开始转发世界事件（包括 EntitySpawn）给客户端
                    startForwardingWorldEvents(entity, worldStream, playerId);

                    Mono<WorldEvent> enterSuccess = worldStream.filter(WorldEvent::hasEnterSuccess).next();
                    Mono<WorldEvent> initComplete = worldStream.filter(WorldEvent::hasInitialSpawnComplete).next();

                    return enterSuccess.then(initComplete)
                            .map(event -> new TaskProgress("enter_world", "世界就绪", 1.0f, false))
                            .flux()
                            .onErrorResume(e -> {
                                log.error("World entry failed for playerId={}, error={}", playerId, e.getMessage());
                                worldGrpcClient.destroyWorld(worldId).subscribe();
                                return Mono.just(new TaskProgress("enter_world", "创建大世界失败", 0f, true));
                            });
                });
    }

    /**
     * 立即开始转发世界事件给客户端（用于加载阶段和后续 IN_WORLD 状态）。
     * 此方法会被加载流程和 IN_WORLD 状态动作分别调用，通过检查是否已有订阅避免重复。
     */
    private void startForwardingWorldEvents(Entity client, Flux<WorldEvent> worldStream, String playerId) {
        WorldHolder holder = client.requireComponent(WorldHolder.class);
        // 避免重复订阅：如果已经有一个活跃的订阅，则不再创建
        if (holder.getWorldEventSubscription() != null && !holder.getWorldEventSubscription().isDisposed()) {
            return;
        }

        var session = client.requireComponent(SessionHolder.class).getSession();
        PushStream worldPushStream = session.openPushStream(MessageType.SC_WORLD_EVENT);

        Disposable subscription = worldStream
                .doOnNext(grpcEvent -> {
                    var clientEvent = WorldEventConverter.convert(grpcEvent, playerId);
                    worldPushStream.push(clientEvent.toByteArray());
                })
                .doOnError(error -> {
                    log.error("World event stream error, closing push stream", error);
                    worldPushStream.complete();
                })
                .doOnComplete(() -> {
                    log.info("World event stream completed normally");
                    worldPushStream.complete();
                })
                .subscribe();

        holder.setWorldEventSubscription(subscription);
        holder.setWorldPushStream(worldPushStream);
    }
}