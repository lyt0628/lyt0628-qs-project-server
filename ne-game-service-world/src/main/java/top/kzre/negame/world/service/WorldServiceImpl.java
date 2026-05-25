package top.kzre.negame.world.service;

import com.google.protobuf.Empty;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.context.ApplicationEventPublisher;
import top.kzre.negame.messages.model.common.v1.Vector3;
import top.kzre.negame.world.event.PlayerEnterWorldEvent;
import top.kzre.negame.world.mq.PlayerSnapshotMessageClient;
import top.kzre.negame.world.util.ProtoUtils;
import top.kzre.negame.world.world.WorldInstance;
import top.kzre.negame.world.world.WorldManager;
import top.kzre.negame.worldgrpc.proto.*;

import java.util.UUID;

@Slf4j
@GrpcService
public class WorldServiceImpl extends WorldServiceGrpc.WorldServiceImplBase {

    private final ApplicationEventPublisher publisher;
    private final WorldManager worldManager;
    private final PlayerSnapshotMessageClient messageClient;
    private final PlayerInputHandler playerInputHandler;

    public WorldServiceImpl(ApplicationEventPublisher publisher, WorldManager worldManager, PlayerSnapshotMessageClient messageClient, PlayerInputHandler playerInputHandler) {
        this.publisher = publisher;
        this.worldManager = worldManager;
        this.messageClient = messageClient;
        this.playerInputHandler = playerInputHandler;
    }

    @Override
    public void createWorld(CreateWorldRequest request,
                            StreamObserver<CreateWorldResponse> responseObserver) {
        log.info(">>> createWorld request: playerId={}", request.getPlayerId());
        messageClient.sendSnapshot("lyt0628", UUID.randomUUID().toString());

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


        WorldInstance world = worldManager.getWorld(worldId);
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
                obs.onNext(WorldEvent.newBuilder() // 发送进入成功事件
                        .setEnterSuccess(WorldEnterSuccess.getDefaultInstance()).build());
                // 如果已有实体，可能需要发送 WorldInitialSpawnComplete
                if (world.getEntityManager().existsByEntityId(playerId)) {
                    obs.onNext(WorldEvent.newBuilder() // 发送初始化生成完毕事件
                            .setInitialSpawnComplete(WorldInitialSpawnComplete.getDefaultInstance()).build());
                }
            });
            return;
        }


        world.addPlayer(playerId, responseObserver);
        publisher.publishEvent(new PlayerEnterWorldEvent(playerId, worldId));
        log.info("enterWorld: player added, playerId={}", playerId); // TODO 日志移动到事件发布地方做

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

    @Override
    public void playerMove(PlayerMoveIntent request, StreamObserver<Empty> responseObserver) {
        log.info(">>> receive player move grpc request.");
        // TODO 处理玩家移动逻辑
        String playerId = request.getPlayerId();
        Vector3 direction = request.getDirection();
        boolean isRun = request.getIsRun();
        boolean isJumping = request.getIsJumping();

        playerInputHandler.playerMove(playerId, new top.kzre.negame.world.model.PlayerMoveIntent(
                ProtoUtils.convertNullable(direction),
                isRun, isJumping
        ));

        responseObserver.onNext(Empty.getDefaultInstance());
        responseObserver.onCompleted();
    }
}