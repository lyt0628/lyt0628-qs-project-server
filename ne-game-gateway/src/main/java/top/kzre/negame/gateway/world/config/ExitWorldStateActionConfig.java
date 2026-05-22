package top.kzre.negame.gateway.world.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.StateContext;
import reactor.core.Disposable;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.envelope.PushStream;
import top.kzre.negame.constant.GameStateMachineExtendedStateKeys;
import top.kzre.negame.gateway.config.ClientEvent;
import top.kzre.negame.gateway.config.ClientState;
import top.kzre.negame.gateway.constant.StateMachineActionQualifiers;
import top.kzre.negame.gateway.rpc.WorldGrpcClient;
import top.kzre.negame.gateway.world.component.WorldHolder;

import java.util.function.Function;

@Slf4j
@Configuration
public class ExitWorldStateActionConfig {

    private final WorldGrpcClient worldGrpcClient;

    public ExitWorldStateActionConfig(WorldGrpcClient worldGrpcClient) {
        this.worldGrpcClient = worldGrpcClient;
    }

    @Bean(StateMachineActionQualifiers.EXIT_WORLD_STATE_ACTION)
    public Function<StateContext<ClientState, ClientEvent>, Mono<Void>> exitWorldAction() {
        return stateContext -> {
            Entity client =  stateContext.getExtendedState()
                    .get(GameStateMachineExtendedStateKeys.CLIENT, Entity.class);
            if (client == null) {
                return Mono.empty();
            }

            WorldHolder holder = client.requireComponent(WorldHolder.class);

            // 1. 取消世界事件订阅
            Disposable subscription = holder.getWorldEventSubscription();
            if (subscription != null && !subscription.isDisposed()) {
                subscription.dispose();
                log.info("World event subscription disposed");
            }

            // 2. 关闭推送流
            PushStream pushStream = holder.getWorldPushStream();
            if (pushStream != null) {
                try
                {
                    pushStream.complete();
                    log.info("World push stream completed");
                }catch (IllegalStateException ex){
                    // 客户端连接已经关闭，我们直接忽略这个异常， TODO 拆分出go网关后，我们就不必处理这个了
                    log.info("connection closed. ignore stream error.");
                }
            }

            // 3. 销毁世界（如果存在）
            String worldId = holder.getWorldId();
            if (worldId != null) {
                worldGrpcClient.destroyWorld(worldId)
                        .subscribe(
                                resp -> log.info("World destroyed: {}", worldId),
                                err -> log.error("Failed to destroy world: {}", worldId, err)
                        );
            }

            return Mono.empty();
        };
    }
}