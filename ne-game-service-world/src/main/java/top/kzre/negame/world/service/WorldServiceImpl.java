package top.kzre.negame.world.service;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import top.kzre.negame.world.world.WorldInstanceImpl;
import top.kzre.negame.world.world.WorldManager;
import top.kzre.negame.worldgrpc.proto.*;

@Slf4j
@GrpcService
public class WorldServiceImpl extends WorldServiceGrpc.WorldServiceImplBase {

    private final WorldManager worldManager;

    public WorldServiceImpl(WorldManager worldManager) {
        this.worldManager = worldManager;
    }

    @Override
    public void createWorld(CreateWorldRequest request,
                            StreamObserver<CreateWorldResponse> responseObserver) {
        log.info(">>> createWorld request: playerId={}", request.getPlayerId());
        try {
            String worldId = worldManager.createWorld(request.getPlayerId());
            log.info("<<< createWorld success: worldId={}", worldId);
            responseObserver.onNext(CreateWorldResponse.newBuilder()
                    .setSuccess(true)
                    .setWorldId(worldId)
                    .build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("createWorld failed", e);
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void enterWorld(EnterWorldRequest request,
                           StreamObserver<WorldEvent> responseObserver) {
        String worldId = request.getWorldId();
        String playerId = request.getPlayerId();
        log.info(">>> enterWorld request: worldId={}, playerId={}", worldId, playerId);


        WorldInstanceImpl world = worldManager.getWorld(worldId);
        if (world == null) {
            log.warn("enterWorld: world not found, worldId={}", worldId);
            responseObserver.onError(Status.NOT_FOUND.withDescription("世界不存在").asRuntimeException());
            return;
        }
        if (!world.isOwner(playerId)) {
            log.warn("enterWorld: permission denied, playerId={}", playerId);
            responseObserver.onError(Status.PERMISSION_DENIED.withDescription("不是世界的所有者").asRuntimeException());
            return;
        }

        // 防重复进入
        if (world.getPlayerManager().getObserver(playerId).isPresent()) {
            log.warn("Player already in world, reusing existing connection. playerId={}", playerId);
            // 直接发送进入成功和初始完成事件（假设世界已生成）
            world.getPlayerManager().getObserver(playerId).ifPresent(obs -> {
                obs.onNext(WorldEvent.newBuilder().setEnterSuccess(WorldEnterSuccess.getDefaultInstance()).build());
                // 如果已有实体，可能需要发送 WorldInitialSpawnComplete
                if (world.getEntityManager().existsByEntityId(playerId)) {
                    obs.onNext(WorldEvent.newBuilder().setInitialSpawnComplete(WorldInitialSpawnComplete.getDefaultInstance()).build());
                }
            });
            return;
        }


        world.addPlayer(playerId, responseObserver);
        log.info("enterWorld: player added, playerId={}", playerId);

        // 发送进入成功
        responseObserver.onNext(WorldEvent.newBuilder()
                .setEnterSuccess(WorldEnterSuccess.getDefaultInstance())
                .build());
        log.info("enterWorld: sent WorldEnterSuccess, playerId={}", playerId);

        world.addPendingPlayer(playerId);
        log.info("enterWorld: added pending player, playerId={}", playerId);

        world.performInitialSpawn(playerId);
        log.info("enterWorld: performInitialSpawn initiated, playerId={}", playerId);
    }

    @Override
    public void destroyWorld(DestroyWorldRequest request,
                             StreamObserver<DestroyWorldResponse> responseObserver) {
        log.info(">>> destroyWorld request: worldId={}", request.getWorldId());
        worldManager.destroyWorld(request.getWorldId());
        responseObserver.onNext(DestroyWorldResponse.newBuilder()
                .setSuccess(true)
                .build());
        responseObserver.onCompleted();
        log.info("<<< destroyWorld success: worldId={}", request.getWorldId());
    }
}