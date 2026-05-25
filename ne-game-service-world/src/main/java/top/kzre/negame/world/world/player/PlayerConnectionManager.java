package top.kzre.negame.world.world.player;

import io.grpc.stub.StreamObserver;
import top.kzre.negame.worldgrpc.proto.WorldEvent;

import java.util.Optional;
import java.util.Set;

public interface PlayerConnectionManager {
    void register(String playerId, StreamObserver<WorldEvent> observer, String entityId);

    void unregister(String playerId);

    Optional<StreamObserver<WorldEvent>> getObserver(String playerId);

    Set<String> getOnlinePlayerIds();

    boolean isEmpty();
}