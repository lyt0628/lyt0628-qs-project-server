package top.kzre.negame.world.world.aoi;

import icu.lyt0628.physics.api.math.Vector3;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import top.kzre.neframework.engine.GameObject;
import top.kzre.negame.world.entity.Entity;
import top.kzre.negame.world.entity.EntityManager;
import top.kzre.negame.world.util.ProtoConverter;
import top.kzre.negame.world.world.PlayerManager;
import top.kzre.negame.worldgrpc.proto.EntityDespawn;
import top.kzre.negame.worldgrpc.proto.EntitySpawn;
import top.kzre.negame.worldgrpc.proto.EntityUpdate;
import top.kzre.negame.worldgrpc.proto.WorldEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
        if (playerManager.isEmpty() || allEntities.isEmpty()) return;

        // 构建当前实体 ID 集合，用于清理消失实体
        Set<String> currentEntityIds = new HashSet<>();
        for (GameObject go : allEntities) {
            Entity entity = go.requireComponent(Entity.class);
            currentEntityIds.add(entity.getEntityId());
        }

        for (String playerId : playerManager.getOnlinePlayerIds()) {
            StreamObserver<WorldEvent> observer = playerManager.getObserver(playerId).orElse(null);
            if (observer == null) continue;

            String selfEntityId = playerManager.getPlayerEntityId(playerId).orElse(null);
            if (selfEntityId == null) continue;

            Vector3 playerPos = entityManager.findByEntityId(selfEntityId)
                    .map(go -> go.getTransform().getPosition())
                    .orElse(null);
            if (playerPos == null) continue;

            // 获取该玩家私有的已知位置缓存
            Map<String, Vector3> lastKnownPositions = playerManager.getOrCreateKnownPositions(playerId);

            for (GameObject go : allEntities) {
                Entity entity = go.requireComponent(Entity.class);
                String entityId = entity.getEntityId();
                // 不再跳过自身实体，因为客户端需要接收自身状态同步（用于本地验证/校正）

                Vector3 entityPos = go.getTransform().getPosition();
                float dx = playerPos.getX() - entityPos.getX();
                float dy = playerPos.getY() - entityPos.getY();
                float dz = playerPos.getZ() - entityPos.getZ();
                float distSqr = dx * dx + dy * dy + dz * dz;

                if (distSqr <= radiusSqr) {
                    Vector3 lastPos = lastKnownPositions.get(entityId);
                    if (lastPos == null) {
                        // 新进入 AOI
                        log.info("AOI SPAWN: entityId={}, pos=({}, {}, {})", entityId, entityPos.getX(), entityPos.getY(), entityPos.getZ());
                        observer.onNext(WorldEvent.newBuilder()
                                .setEntitySpawn(EntitySpawn.newBuilder()
                                        .setEntityId(entityId)
                                        .setPosition(ProtoConverter.toProto(entityPos))
                                        .setRotation(ProtoConverter.toProto(go.getTransform().getRotation())))
                                .build());
                    } else if (!lastPos.equals(entityPos)) {
                        log.info("AOI UPDATE: entityId={}, oldPos=({}, {}, {}), newPos=({}, {}, {})",
                                entityId, lastPos.getX(), lastPos.getY(), lastPos.getZ(),
                                entityPos.getX(), entityPos.getY(), entityPos.getZ());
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
                        log.info("AOI DESPAWN: entityId={}", entityId);
                        observer.onNext(WorldEvent.newBuilder()
                                .setEntityDespawn(EntityDespawn.newBuilder().setEntityId(entityId))
                                .build());
                        lastKnownPositions.remove(entityId);
                    }
                }
            }

            // 清理已经消失的实体（在 currentEntityIds 中不存在）
            lastKnownPositions.keySet().removeIf(id -> !currentEntityIds.contains(id));
        }
    }
}