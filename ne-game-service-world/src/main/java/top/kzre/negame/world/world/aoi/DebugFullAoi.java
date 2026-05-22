package top.kzre.negame.world.world.aoi;

import icu.lyt0628.physics.api.math.Vector3;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import top.kzre.neframework.engine.GameObject;
import top.kzre.negame.world.entity.Entity;
import top.kzre.negame.world.entity.EntityManager;
import top.kzre.negame.world.util.ProtoConverter;
import top.kzre.negame.world.world.PlayerManager;
import top.kzre.negame.worldgrpc.proto.EntitySpawn;
import top.kzre.negame.worldgrpc.proto.EntityUpdate;
import top.kzre.negame.worldgrpc.proto.WorldEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
public class DebugFullAoi implements AoiStrategy {
    @Override
    public void broadcast(PlayerManager playerManager,
                          List<GameObject> allEntities,
                          EntityManager entityManager) {
        if (playerManager.isEmpty()) {
            log.warn("DEBUG-AOI: No players online, skipping broadcast");
            return;
        }
        if (allEntities.isEmpty()) {
            log.warn("DEBUG-AOI: No entities in world, skipping broadcast");
            return;
        }

        Set<String> currentEntityIds = new HashSet<>();
        for (GameObject go : allEntities) {
            Entity entity = go.requireComponent(Entity.class);
            currentEntityIds.add(entity.getEntityId());
        }

        for (String playerId : playerManager.getOnlinePlayerIds()) {
            StreamObserver<WorldEvent> observer = playerManager.getObserver(playerId).orElse(null);
            if (observer == null) {
                log.warn("DEBUG-AOI: No observer for player {}", playerId);
                continue;
            }

            Map<String, Vector3> lastKnownPositions = playerManager.getOrCreateKnownPositions(playerId);

            for (GameObject go : allEntities) {
                Entity entity = go.requireComponent(Entity.class);
                String entityId = entity.getEntityId();

                Vector3 entityPos = go.getTransform().getPosition();
                Vector3 lastPos = lastKnownPositions.get(entityId);

                if (lastPos == null) {
                    log.info("DEBUG-AOI SPAWN: entityId={}, pos=({}, {}, {})",
                            entityId, entityPos.getX(), entityPos.getY(), entityPos.getZ());
                    observer.onNext(WorldEvent.newBuilder()
                            .setEntitySpawn(EntitySpawn.newBuilder()
                                    .setEntityId(entityId)
                                    .setPosition(ProtoConverter.toProto(entityPos))
                                    .setRotation(ProtoConverter.toProto(go.getTransform().getRotation())))
                            .build());
                } else {
                    log.info("DEBUG-AOI UPDATE: entityId={}, pos=({}, {}, {})",
                            entityId, entityPos.getX(), entityPos.getY(), entityPos.getZ());
                    observer.onNext(WorldEvent.newBuilder()
                            .setEntityUpdate(EntityUpdate.newBuilder()
                                    .setEntityId(entityId)
                                    .setPosition(ProtoConverter.toProto(entityPos))
                                    .setRotation(ProtoConverter.toProto(go.getTransform().getRotation())))
                            .build());
                }
                lastKnownPositions.put(entityId, entityPos);
            }

            // 清理已消失实体
            lastKnownPositions.keySet().removeIf(id -> !currentEntityIds.contains(id));
        }
    }
}