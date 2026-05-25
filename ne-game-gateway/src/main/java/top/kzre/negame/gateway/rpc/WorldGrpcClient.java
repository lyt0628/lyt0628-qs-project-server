package top.kzre.negame.gateway.rpc;

import com.google.protobuf.Empty;
import icu.lyt0628.physics.api.math.Vector3;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.negame.gateway.util.GrpcReactorUtils;
import top.kzre.negame.gateway.util.ProtoUtils;
import top.kzre.negame.worldgrpc.proto.*;

@Component
public class WorldGrpcClient {

    @GrpcClient("world-service")
    private WorldServiceGrpc.WorldServiceStub asyncStub;

    public Mono<CreateWorldResponse> createWorld(String playerId) {
        CreateWorldRequest request = CreateWorldRequest.newBuilder()
                .setPlayerId(playerId)
                .build();
        return GrpcReactorUtils.<CreateWorldResponse>toMono(
                        observer -> asyncStub.createWorld(request, observer))
                .filter(CreateWorldResponse::getSuccess)
                .switchIfEmpty(Mono.error(new RuntimeException("创建世界失败")));
    }

    public Flux<WorldEvent> enterWorld(String worldId, String playerId) {
        EnterWorldRequest request = EnterWorldRequest.newBuilder()
                .setWorldId(worldId)
                .setPlayerId(playerId)
                .build();
        return GrpcReactorUtils.toFlux(observer -> asyncStub.enterWorld(request, observer));
    }

    public Mono<DestroyWorldResponse> destroyWorld(String worldId) {
        DestroyWorldRequest request = DestroyWorldRequest.newBuilder()
                .setWorldId(worldId)
                .build();
        return GrpcReactorUtils.toMono(observer -> asyncStub.destroyWorld(request, observer));
    }

    public Mono<Void> playerMove(String playerId, Vector3 direction, boolean isRun, boolean isJump) {
        PlayerMoveIntent request = PlayerMoveIntent.newBuilder()
                .setPlayerId(playerId)
                .setDirection(ProtoUtils.convert(direction))
                .setIsRun(isRun)
                .setIsJumping(isJump)
                .build();
        return GrpcReactorUtils.toEmptyMono(observer -> asyncStub.playerMove(request, observer));
    }
}