package top.kzre.negame.world.service;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import top.kzre.negame.world.world.WorldManager;
import top.kzre.negame.world.world.WorldInstance;
import top.kzre.negame.worldgrpc.proto.*;

@GrpcService
public class WorldServiceImpl extends WorldServiceGrpc.WorldServiceImplBase {

    private final WorldManager worldManager;

    public WorldServiceImpl(WorldManager worldManager) {
        this.worldManager = worldManager;
    }

    @Override
    public void createWorld(CreateWorldRequest request,
                            StreamObserver<CreateWorldResponse> responseObserver) {
        // 校验 token（可调用 Auth 服务或本地 JWT）
        String worldId = worldManager.createWorld(request.getPlayerId());
        responseObserver.onNext(CreateWorldResponse.newBuilder()
                .setSuccess(true)
                .setWorldId(worldId)
                .build());
        responseObserver.onCompleted();
    }

    @Override
    public void enterWorld(EnterWorldRequest request,
                           StreamObserver<WorldEvent> responseObserver) {
        String worldId = request.getWorldId();
        WorldInstance world = worldManager.getWorld(worldId);
        if (world == null) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription("世界不存在").asRuntimeException());
            return;
        }

        // 将玩家加入世界，同时传入战斗快照
        world.addPlayer(request.getPlayerId(), responseObserver);
        // 加载玩家战斗属性到世界内实体
//        world.applyCombatData(request.getPlayerId(), request.getCombatData());

        // 发送进入成功事件
        responseObserver.onNext(WorldEvent.newBuilder()
                .setEnterSuccess(WorldEnterSuccess.getDefaultInstance())
                .build());

        // 保持 observer 不关闭，后续通过 update 循环持续推送事件
    }

    @Override
    public void leaveWorld(LeaveWorldRequest request,
                           StreamObserver<LeaveWorldResponse> responseObserver) {
        WorldInstance world = worldManager.getWorld(request.getWorldId());
        if (world != null) {
            world.removePlayer(request.getPlayerId());
        }
        responseObserver.onNext(LeaveWorldResponse.newBuilder().setSuccess(true).build());
        responseObserver.onCompleted();
    }

    @Override
    public void destroyWorld(DestroyWorldRequest request,
                             StreamObserver<DestroyWorldResponse> responseObserver) {
        worldManager.destroyWorld(request.getWorldId());
        responseObserver.onNext(DestroyWorldResponse.newBuilder().setSuccess(true).build());
        responseObserver.onCompleted();
    }
}