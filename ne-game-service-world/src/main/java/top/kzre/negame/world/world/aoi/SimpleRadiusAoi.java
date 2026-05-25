package top.kzre.negame.world.world.aoi;

import icu.lyt0628.physics.api.math.Vector3;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import top.kzre.neframework.engine.GameObject;
import top.kzre.negame.world.entity.Entity;
import top.kzre.negame.world.entity.EntityManager;
import top.kzre.negame.world.util.ProtoUtils;
import top.kzre.negame.world.world.player.PlayerManager;
import top.kzre.negame.worldgrpc.proto.EntityDespawn;
import top.kzre.negame.worldgrpc.proto.EntitySpawn;
import top.kzre.negame.worldgrpc.proto.EntityUpdate;
import top.kzre.negame.worldgrpc.proto.WorldEvent;

import java.util.*;

@Slf4j
public class SimpleRadiusAoi implements AoiStrategy {

    private final float radiusSqr;

    public SimpleRadiusAoi(float radius) {
        this.radiusSqr = radius * radius;
    }

    @Override
    public void broadcast(PlayerManager playerManager,
                          List<GameObject> allEntities,
                          EntityManager entityManager) {
        if (playerManager.isEmpty() || allEntities.isEmpty()) {
            return;
        }

        // 构建当前存在的实体 ID 集合，用于清理消失实体
        Set<String> currentEntityIds = new HashSet<>();
        for (GameObject go : allEntities) {
            Entity entity = go.requireComponent(Entity.class);
            currentEntityIds.add(entity.getEntityId());
        }

        for (String playerId : playerManager.getOnlinePlayerIds()) {
            StreamObserver<WorldEvent> observer = playerManager.getObserver(playerId).orElse(null);
            if (observer == null) continue;

            String selfEntityId = playerManager.getPlayerEntityId(playerId).orElse(null);
            if (selfEntityId == null) {
                log.warn("AOI: Player {} has no associated entity, skipping", playerId);
                continue;
            }

            Vector3 playerPos = entityManager.findByEntityId(selfEntityId)
                    .map(go -> go.getTransform().getPosition())
                    .orElse(null);
            if (playerPos == null) {
                log.warn("AOI: Cannot find position for player {} entity {}", playerId, selfEntityId);
                continue;
            }

            Map<String, Vector3> lastKnownPositions = playerManager.getOrCreateKnownPositions(playerId);

            for (GameObject go : allEntities) {
                Entity entity = go.requireComponent(Entity.class);
                String entityId = entity.getEntityId();

                // 跳过玩家自身
                if (Objects.equals(selfEntityId, entityId)) {
                    continue;
                }

                Vector3 entityPos = go.getTransform().getPosition();
                float dx = playerPos.getX() - entityPos.getX();
                float dy = playerPos.getY() - entityPos.getY();
                float dz = playerPos.getZ() - entityPos.getZ();
                float distSqr = dx * dx + dy * dy + dz * dz;

                if (distSqr <= radiusSqr) {
                    Vector3 lastPos = lastKnownPositions.get(entityId);
                    if (lastPos == null) {
                        log.debug("AOI SPAWN: playerId={}, entityId={}, pos=({}, {}, {})",
                                playerId, entityId, entityPos.getX(), entityPos.getY(), entityPos.getZ());
                        observer.onNext(WorldEvent.newBuilder()
                                .setEntitySpawn(EntitySpawn.newBuilder()
                                        .setEntityId(entityId)
                                        .setPosition(ProtoUtils.convert(entityPos))
                                        .setRotation(ProtoUtils.convert(go.getTransform().getRotation())))
                                .build());
                    } else if (!lastPos.equals(entityPos)) {
                        log.debug("AOI UPDATE: playerId={}, entityId={}, pos=({}, {}, {})",
                                playerId, entityId, entityPos.getX(), entityPos.getY(), entityPos.getZ());
                        observer.onNext(WorldEvent.newBuilder()
                                .setEntityUpdate(EntityUpdate.newBuilder()
                                        .setEntityId(entityId)
                                        .setPosition(ProtoUtils.convert(entityPos))
                                        .setRotation(ProtoUtils.convert(go.getTransform().getRotation())))
                                .build());
                    }
                    lastKnownPositions.put(entityId, entityPos);
                } else {
                    // 离开 AOI 范围
                    if (lastKnownPositions.containsKey(entityId)) {
                        log.debug("AOI DESPAWN: playerId={}, entityId={}", playerId, entityId);
                        observer.onNext(WorldEvent.newBuilder()
                                .setEntityDespawn(EntityDespawn.newBuilder().setEntityId(entityId))
                                .build());
                        lastKnownPositions.remove(entityId);
                    }
                }
            }

            // 清理已经消失的实体（不在当前世界中）
            lastKnownPositions.keySet().removeIf(id -> !currentEntityIds.contains(id));
        }
    }
}