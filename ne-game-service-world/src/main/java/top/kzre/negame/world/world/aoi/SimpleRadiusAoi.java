package top.kzre.negame.world.world.aoi;

import icu.lyt0628.physics.api.math.Vector3;
import io.grpc.stub.StreamObserver;
import top.kzre.neframework.engine.GameObject;
import top.kzre.negame.world.entity.Entity;
import top.kzre.negame.world.entity.EntityManager;
import top.kzre.negame.world.util.ProtoConverter;
import top.kzre.negame.world.world.PlayerManager;
import top.kzre.negame.worldgrpc.proto.EntityDespawn;
import top.kzre.negame.worldgrpc.proto.EntitySpawn;
import top.kzre.negame.worldgrpc.proto.EntityUpdate;
import top.kzre.negame.worldgrpc.proto.WorldEvent;

import java.util.List;
import java.util.Map;

public class SimpleRadiusAoi implements AoiStrategy {

    private final float radiusSqr;

    public SimpleRadiusAoi(float radius) {
        this.radiusSqr = radius * radius;
    }

    @Override
    public void broadcast(PlayerManager playerManager,
                          List<GameObject> allEntities,
                          Map<String, Vector3> lastKnownPositions,
                          EntityManager entityManager) {
        if (playerManager.isEmpty() || allEntities.isEmpty()) return;

        for (String playerId : playerManager.getOnlinePlayerIds()) {
            StreamObserver<WorldEvent> observer = playerManager.getObserver(playerId).orElse(null);
            if (observer == null) continue;

            String selfEntityId = playerManager.getPlayerEntityId(playerId).orElse(null);
            if (selfEntityId == null) continue;

            Vector3 playerPos = entityManager.findByEntityId(selfEntityId)
                    .map(go -> go.getTransform().getPosition())
                    .orElse(null);
            if (playerPos == null) continue;

            for (GameObject go : allEntities) {
                Entity entity = go.requireComponent(Entity.class);
                String entityId = entity.getEntityId();
                if (entityId.equals(selfEntityId)) continue; // 跳过玩家自身

                Vector3 entityPos = go.getTransform().getPosition();
                float dx = playerPos.getX() - entityPos.getX();
                float dy = playerPos.getY() - entityPos.getY();
                float dz = playerPos.getZ() - entityPos.getZ();
                float distSqr = dx * dx + dy * dy + dz * dz;

                if (distSqr <= radiusSqr) {
                    Vector3 lastPos = lastKnownPositions.get(entityId);
                    if (lastPos == null) {
                        observer.onNext(WorldEvent.newBuilder()
                                .setEntitySpawn(EntitySpawn.newBuilder()
                                        .setEntityId(entityId)
                                        .setPosition(ProtoConverter.toProto(entityPos))
                                        .setRotation(ProtoConverter.toProto(go.getTransform().getRotation())))
                                .build());
                    } else if (!lastPos.equals(entityPos)) {
                        observer.onNext(WorldEvent.newBuilder()
                                .setEntityUpdate(EntityUpdate.newBuilder()
                                        .setEntityId(entityId)
                                        .setPosition(ProtoConverter.toProto(entityPos))
                                        .setRotation(ProtoConverter.toProto(go.getTransform().getRotation())))
                                .build());
                    }
                    lastKnownPositions.put(entityId, entityPos);
                } else {
                    if (lastKnownPositions.containsKey(entityId)) {
                        observer.onNext(WorldEvent.newBuilder()
                                .setEntityDespawn(EntityDespawn.newBuilder().setEntityId(entityId))
                                .build());
                        lastKnownPositions.remove(entityId);
                    }
                }
            }
        }
    }
}