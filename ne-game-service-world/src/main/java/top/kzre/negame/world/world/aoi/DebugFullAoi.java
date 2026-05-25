package top.kzre.negame.world.world.aoi;

import icu.lyt0628.physics.api.math.Vector3;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import top.kzre.neframework.engine.GameObject;
import top.kzre.negame.world.entity.Entity;
import top.kzre.negame.world.entity.EntityManager;
import top.kzre.negame.world.util.ProtoUtils;
import top.kzre.negame.world.world.player.PlayerManager;
import top.kzre.negame.worldgrpc.proto.EntitySpawn;
import top.kzre.negame.worldgrpc.proto.EntityUpdate;
import top.kzre.negame.worldgrpc.proto.WorldEvent;

import java.util.*;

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

        // 构建当前存在的实体 ID 集合，用于清理消失实体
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

            // 获取该玩家的自身实体 ID，用于跳过自己
            String selfEntityId = playerManager.getPlayerEntityId(playerId).orElse(null);
            if (selfEntityId == null) {
                log.warn("DEBUG-AOI: Player {} has no associated entity, skipping broadcast", playerId);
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
                Vector3 lastPos = lastKnownPositions.get(entityId);

                if (lastPos == null) {
                    log.debug("DEBUG-AOI SPAWN: playerId={}, entityId={}, pos=({}, {}, {})",
                            playerId, entityId, entityPos.getX(), entityPos.getY(), entityPos.getZ());
                    observer.onNext(WorldEvent.newBuilder()
                            .setEntitySpawn(EntitySpawn.newBuilder()
                                    .setEntityId(entityId)
                                    .setPosition(ProtoUtils.convert(entityPos))
                                    .setRotation(ProtoUtils.convert(go.getTransform().getRotation())))
                            .build());
                } else if (!lastPos.equals(entityPos)) {
                    log.debug("DEBUG-AOI UPDATE: playerId={}, entityId={}, pos=({}, {}, {})",
                            playerId, entityId, entityPos.getX(), entityPos.getY(), entityPos.getZ());
                    observer.onNext(WorldEvent.newBuilder()
                            .setEntityUpdate(EntityUpdate.newBuilder()
                                    .setEntityId(entityId)
                                    .setPosition(ProtoUtils.convert(entityPos))
                                    .setRotation(ProtoUtils.convert(go.getTransform().getRotation())))
                            .build());
                }
                lastKnownPositions.put(entityId, entityPos);
            }

            // 清理已消失的实体
            lastKnownPositions.keySet().removeIf(id -> !currentEntityIds.contains(id));
        }
    }
}