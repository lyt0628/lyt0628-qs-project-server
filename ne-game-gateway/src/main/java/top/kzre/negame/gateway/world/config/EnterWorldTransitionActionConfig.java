package top.kzre.negame.gateway.world.config;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateContext;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.envelope.PushStream;
import top.kzre.negame.abstraction.player.Player;
import top.kzre.negame.abstraction.util.EntityTaskCoordinatorFactory;
import top.kzre.negame.abstraction.util.progress.ProgressEvent;
import top.kzre.negame.abstraction.util.progress.TaskCoordinator;
import top.kzre.negame.constant.GameStateMachineExtendedStateKeys;
import top.kzre.negame.game.player.component.PlayerSessionComponent;
import top.kzre.negame.gateway.config.ClientEvent;
import top.kzre.negame.gateway.config.ClientState;
import top.kzre.negame.gateway.constant.StateMachineActionQualifiers;
import top.kzre.negame.gateway.rpc.WorldGrpcClient;
import top.kzre.negame.gateway.util.SessionHolder;
import top.kzre.negame.gateway.world.component.WorldHolder;
import top.kzre.negame.messages.MessageType;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * 加载大世界需要做的准备工作的行动
 */
@Slf4j
@Configuration
public class EnterWorldTransitionActionConfig {

    @Bean(StateMachineActionQualifiers.ENTER_WORLD_TRANSITION_ACTION)
    public Function<StateContext<ClientState, ClientEvent>, Mono<Void>> enterWorldAction(
            @Qualifier("loadWorldTaskCoordinator") EntityTaskCoordinatorFactory factory,
            WorldGrpcClient worldGrpcClient) {

        return stateContext -> {
            log.info("Enter world action triggered");
            Entity client = stateContext.getExtendedState()
                    .get(GameStateMachineExtendedStateKeys.CLIENT, Entity.class);
            if (client == null) {
                log.error("Client entity not found in state context");
                return Mono.error(new IllegalStateException("Client entity not found"));
            }

            var session = client.requireComponent(SessionHolder.class).getSession();
            PushStream stream = session.openPushStream(MessageType.SC_LOAD_WORLD_PROGRESS);

            Optional<Player> player = client.requireComponent(PlayerSessionComponent.class).player();
            if (player.isEmpty()) {
                log.warn("Player not found, aborting enter world");
                safePushFail(stream, "Player not found");
                safeComplete(stream);
                return Mono.error(new IllegalStateException("Player not associated with client"));
            }

            String playerId = player.get().getPlayerId();
            log.info("Player {} initiating enter world", playerId);

            TaskCoordinator coordinator = factory.create(client);
            Flux<ProgressEvent> sharedProgress = coordinator.start()
                    .doOnSubscribe(s -> log.info("World loading started for player {}", playerId))
                    .share();

            // 1. 将进度事件推送给客户端（独立订阅，不影响主流程）
            sharedProgress
                    .takeUntil(event -> event.getType() == ProgressEvent.EventType.COMPLETED
                            || event.getType() == ProgressEvent.EventType.FAILED)
                    .map(this::toProtobufOrNull)
                    .filter(Objects::nonNull)
                    .doOnNext(ev -> {
                        log.info("Pushing progress: type={}, progress={}, msg={}",
                                ev.getType(), ev.getProgress(), ev.getMessage());
                        stream.push(ev.toByteArray());
                    })
                    .doFinally(sig -> safeComplete(stream))
                    .subscribe();

            // 2. 等待加载完成或失败，驱动状态机
            return sharedProgress
                    .doOnNext(e -> log.info(e.toString()))
                    .filter(e -> e.getType() == ProgressEvent.EventType.COMPLETED
                            || e.getType() == ProgressEvent.EventType.FAILED)
                    .take(1)
                    .flatMap(lastEvent -> {
                        if (lastEvent.getType() == ProgressEvent.EventType.COMPLETED) {
                            log.info("Player {} world loading completed successfully", playerId);

                            // 世界事件流已在 LoadWorldTaskConfig 中保存到 WorldHolder，此处无需再保存
                            // 直接通知状态机进入 IN_WORLD 状态，后续由 IN_WORLD 状态的动作负责转发事件
                            return stateContext.getStateMachine()
                                    .sendEvent(Mono.just(MessageBuilder
                                            .withPayload(ClientEvent.ENTER_WORLD_SUCCESS)
                                            .build()))
                                    .then();
                        } else {
                            log.warn("Player {} world loading failed", playerId);
                            // 确保世界被销毁（如果尚未）
                            try {
                                WorldHolder holder = client.requireComponent(WorldHolder.class);
                                if (holder.getWorldId() != null) {
                                    worldGrpcClient.destroyWorld(holder.getWorldId()).subscribe(
                                            x -> {
                                            },
                                            ex -> log.error("destroy world error. id={}", holder.getWorldId())
                                    );
                                }
                            } catch (Exception ignored) {
                                log.error("error when destroy world.");
                            }
                            return Mono.error(new IllegalStateException(lastEvent.getMessage())); // 不转移状态机
                        }
                    })
                    .doOnError(e -> log.error("Unexpected error in enter world action", e))
                    .then();
        };
    }

    // ===== 工具方法 =====

    private void safePushFail(PushStream stream, String message) {
        try {
            stream.push(top.kzre.negame.messages.msg.world.v1.ProgressEvent.newBuilder()
                    .setType(top.kzre.negame.messages.msg.world.v1.ProgressEventType.FAILED)
                    .setProgress(-1)
                    .setMessage(message)
                    .build().toByteArray());
        } catch (Exception e) {
            log.warn("Could not send fail progress to client", e);
        }
    }

    private void safeComplete(PushStream stream) {
        try {
            stream.complete();
        } catch (Exception ignored) {
        }
    }

    private top.kzre.negame.messages.msg.world.v1.ProgressEvent toProtobufOrNull(ProgressEvent event) {
        top.kzre.negame.messages.msg.world.v1.ProgressEvent.Builder builder =
                top.kzre.negame.messages.msg.world.v1.ProgressEvent.newBuilder()
                        .setProgress(event.getProgress())
                        .setMessage(Objects.toString(event.getMessage(), ""));

        if (event.getTaskId() != null) {
            builder.setTaskId(event.getTaskId());
        }
        if (builder.getProgress() == 0.0f && builder.getMessage().isEmpty()) {
            return null;
        }
        switch (event.getType()) {
            case COMPLETED:
                builder.setType(top.kzre.negame.messages.msg.world.v1.ProgressEventType.COMPLETED);
                break;
            case UPDATED:
                builder.setType(top.kzre.negame.messages.msg.world.v1.ProgressEventType.UPDATED);
                break;
            case FAILED:
            case ERROR:
                builder.setType(top.kzre.negame.messages.msg.world.v1.ProgressEventType.FAILED);
                if (event.getError() != null && event.getError().getMessage() != null) {
                    builder.setErrorMessage(event.getError().getMessage());
                }
                break;
            case TRACKED:
                return null;   // 不发送给客户端
        }
        return builder.build();
    }
}