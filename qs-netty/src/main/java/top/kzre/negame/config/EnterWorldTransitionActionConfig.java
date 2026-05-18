package top.kzre.negame.config;

import icu.lyt0628.qs.core.client.ChannelRequestSenderHolder;
import icu.lyt0628.qs.proto.msg.world.v2.ProgressEventType;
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
import top.kzre.neframework.network.ChannelRequestSender;
import top.kzre.neframework.network.DefaultStreamRequest;
import top.kzre.neframework.network.StreamRequest;
import top.kzre.negame.abstraction.player.Player;
import top.kzre.negame.abstraction.util.EntityTaskCoordinatorFactory;
import top.kzre.negame.abstraction.util.progress.ProgressEvent;
import top.kzre.negame.abstraction.util.progress.TaskCoordinator;
import top.kzre.negame.constant.GameStateMachineHeaderKeys;
import top.kzre.negame.game.player.component.PlayerSessionComponent;
import top.kzre.negame.messages.MessageType;
import top.kzre.negame.util.RequestSenderHolder;
import top.kzre.negame.util.SessionHolder;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

@Slf4j
@Configuration
public class EnterWorldTransitionActionConfig {

    @Bean("enterWorldAction")
    public Function<StateContext<ClientState, ClientEvent>, Mono<Void>> enterWorldAction(
            @Qualifier("loadWorldTaskCoordinator") EntityTaskCoordinatorFactory factory) {

        return stateContext -> {
            log.info("load world");
            Entity client = stateContext.getMessageHeaders()
                    .get(GameStateMachineHeaderKeys.CLIENT, Entity.class);
            if (client == null) {
                log.error("Client entity not found in state context");
                return Mono.error(new IllegalStateException("Client entity not found in state context"));
            }

            // 获取 Player 信息
            var session = client.requireComponent(SessionHolder.class).getSession();
            PushStream stream = session.openPushStream(MessageType.SC_LOAD_WORLD_PROGRESS);

            Optional<Player> player = client.requireComponent(PlayerSessionComponent.class).player();
            if (player.isEmpty()) {
                log.warn("Player not found for client, aborting enter world");
                // 向客户端推送 FAILED 进度事件，告知失败原因
                stream.push(top.kzre.negame.messages.msg.world.v1.ProgressEvent.newBuilder()
                        .setType(top.kzre.negame.messages.msg.world.v1.ProgressEventType.FAILED)
                        .setProgress(-1)
                        .setMessage("Player not found")
                        .build().toByteArray());
                stream.complete();
                return Mono.error(new IllegalStateException("Player not associated with client"));
            }

            String playerId = player.get().getPlayerId();
            log.info("Player {} initiating enter world", playerId);

            // 1. 创建协调器，启动进度流（share 以供推流和状态监听共用）
            TaskCoordinator coordinator = factory.create(client);
            Flux<ProgressEvent> sharedProgress = coordinator.start()
                    .doOnSubscribe(s -> log.info("World loading started for player {}", playerId))
                    .doOnError(e -> log.error("World loading failed for player {}", playerId, e))
                    .share();

            // 2. 将进度事件转换为 Protobuf 流，并通过 requestStream 推送
            sharedProgress
                    .map(this::toProtobufOrNull)
                    .filter(Objects::nonNull)            // 过滤 TRACKED
            .doOnNext(progressEvent ->
                    stream.push(progressEvent.toByteArray()))
                    .doFinally(signalType->stream.complete())
                    .subscribe(x->{},
                            ex->log.error(ex.getMessage()));

            // 3. 等待进度完成或失败，驱动状态机转移
            return sharedProgress
                    .filter(e -> e.getType() == ProgressEvent.EventType.COMPLETED
                            || e.getType() == ProgressEvent.EventType.FAILED)
                    .take(1)
                    .flatMap(lastEvent -> {
                        if (lastEvent.getType() == ProgressEvent.EventType.COMPLETED) {
                            log.info("Player {} world loading completed successfully", playerId);
                            return stateContext.getStateMachine()
                                    .sendEvent(Mono.just(MessageBuilder
                                            .withPayload(ClientEvent.ENTER_WORLD_SUCCESS)
                                            .build()))
                                    .then();
                        }
                        log.warn("Player {} world loading failed", playerId);
                        return Mono.empty();  // 保持当前状态
                    })
                    .doOnError(e -> log.error("State machine event handling failed for player {}", playerId, e))
                    .then();
        };
    }

    /**
     * 将内部进度事件转为客户端可用的 Protobuf 消息，
     * 过滤 TRACKED，合并 ERROR/FAILED 为 FAILED。
     */
    private icu.lyt0628.qs.proto.msg.world.v2.ProgressEvent toProtobufOrNull(ProgressEvent event) {
        icu.lyt0628.qs.proto.msg.world.v2.ProgressEvent.Builder builder =
                icu.lyt0628.qs.proto.msg.world.v2.ProgressEvent.newBuilder()
                        .setProgress(event.getProgress())
                        .setMessage(Objects.toString(event.getMessage(), ""));

        if (event.getTaskId() != null) {
            builder.setTaskId(event.getTaskId());
        }

        switch (event.getType()) {
            case COMPLETED:
                builder.setType(ProgressEventType.COMPLETED);
                break;
            case UPDATED:
                builder.setType(ProgressEventType.UPDATED);
                break;
            case FAILED:
            case ERROR:
                builder.setType(ProgressEventType.FAILED);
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