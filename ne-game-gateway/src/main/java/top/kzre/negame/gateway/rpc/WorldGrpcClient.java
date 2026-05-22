package top.kzre.negame.gateway.rpc;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.negame.worldgrpc.proto.*;

@Component
public class WorldGrpcClient {

    @GrpcClient("world-service")
    private WorldServiceGrpc.WorldServiceStub asyncStub;

    /**
     * 创建单人世界，返回 worldId（包装为 Mono）
     */
    public Mono<CreateWorldResponse> createWorld(String playerId) {
        return Mono.<CreateWorldResponse>create(sink -> {
                    CreateWorldRequest request = CreateWorldRequest.newBuilder()
                            .setPlayerId(playerId)

                            .build();
                    asyncStub.createWorld(request, new StreamObserver<CreateWorldResponse>() {
                        @Override
                        public void onNext(CreateWorldResponse response) {
                            sink.success(response);
                        }
                        @Override
                        public void onError(Throwable t) {
                            sink.error(t);
                        }
                        @Override
                        public void onCompleted() {
                            // 正常情况下 onNext 会先调用，此方法可留空
                        }
                    });
                }).filter(CreateWorldResponse::getSuccess)
                .switchIfEmpty(Mono.error(new RuntimeException("创建世界失败")));
    }

    /**
     * 玩家进入世界，返回世界事件流
     */
    public Flux<WorldEvent> enterWorld(String worldId, String playerId) {
        EnterWorldRequest request = EnterWorldRequest.newBuilder()
                .setWorldId(worldId)
                .setPlayerId(playerId)
                .build();
        return Flux.create(sink -> {
            asyncStub.enterWorld(request, new StreamObserver<WorldEvent>() {
                @Override
                public void onNext(WorldEvent event) {
                    sink.next(event);
                }
                @Override
                public void onError(Throwable t) {
                    sink.error(t);
                }
                @Override
                public void onCompleted() {
                    sink.complete();
                }
            });
        });
    }

    public Mono<DestroyWorldResponse> destroyWorld(String worldId) {
        return Mono.create(sink -> {
            DestroyWorldRequest request = DestroyWorldRequest.newBuilder()
                    .setWorldId(worldId)
                    .build();
            asyncStub.destroyWorld(request, new StreamObserver<DestroyWorldResponse>() {
                @Override
                public void onNext(DestroyWorldResponse response) {
                    sink.success(response);
                }
                @Override
                public void onError(Throwable t) {
                    sink.error(t);
                }
                @Override
                public void onCompleted() {}
            });
        });
    }
}