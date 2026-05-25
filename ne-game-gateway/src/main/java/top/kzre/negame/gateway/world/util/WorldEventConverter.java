package top.kzre.negame.gateway.world.util;


import top.kzre.negame.messages.model.combat.v1.CombatDataVitals;
import top.kzre.negame.messages.model.entity.v1.EntityData;
import top.kzre.negame.messages.msg.world.v1.*;


/**
 * 将世界服务内部 gRPC 事件转换为客户端可识别的 WorldEvent 消息。
 * 需要补充客户端特有字段（is_self、timestamp 等）。
 */
public final class WorldEventConverter {

    private WorldEventConverter() {
    }

    /**
     * 将服务端 gRPC 事件转换为客户端 WorldEvent，并标记是否为当前玩家自身。
     *
     * @param grpcEvent    世界服务推送的事件
     * @param selfPlayerId 当前玩家的业务ID，用于判断 is_self
     * @return 客户端 WorldEvent
     */
    public static WorldEvent convert(top.kzre.negame.worldgrpc.proto.WorldEvent grpcEvent, String selfPlayerId) {
        WorldEvent.Builder clientEvent = WorldEvent.newBuilder();

        if (grpcEvent.hasEntitySpawn()) {
            var src = grpcEvent.getEntitySpawn();
            EntitySpawn spawn = EntitySpawn.newBuilder()
                    .setEntity(buildEntityData(src))
                    .setIsSelf(selfPlayerId != null && selfPlayerId.equals(src.getEntityId()))
                    .build();
            clientEvent.setSpawn(spawn);
        } else if (grpcEvent.hasEntityUpdate()) {
            var src = grpcEvent.getEntityUpdate();
            EntityUpdate update = EntityUpdate.newBuilder()
                    .setEntityId(src.getEntityId())
                    .setPosition(src.getPosition())
                    .setRotation(src.getRotation())
                    .setTimestamp(System.currentTimeMillis())
                    .setCombatDataVitals(src.hasCombatDataVitals() ? src.getCombatDataVitals() : CombatDataVitals.getDefaultInstance())
                    .build();
            clientEvent.setUpdate(update);
        } else if (grpcEvent.hasEntityDespawn()) {
            var src = grpcEvent.getEntityDespawn();
            EntityDespawn despawn = EntityDespawn.newBuilder()
                    .setEntityId(src.getEntityId())
                    .build();
            clientEvent.setDespawn(despawn);
        } else if (grpcEvent.hasError()) {
            var src = grpcEvent.getError();
            WorldError error = WorldError.newBuilder()
                    .setMessage(src.getMessage())
                    .build();
            clientEvent.setError(error);
        }
        return clientEvent.build();
    }

    /**
     * 根据服务端 Spawn 事件构建客户端需要的 EntityData。
     * <p>
     * TODO：目前缺少 entity_rid、prefab、type 等信息，暂时使用默认值。
     * 后续需要在世界服务的 EntitySpawn 中扩展这些字段，或通过配置服务补充。
     */
    private static EntityData buildEntityData(top.kzre.negame.worldgrpc.proto.EntitySpawn src) {
        return EntityData.newBuilder()
                .setEntityId(src.getEntityId())
                // 后续从世界服务获取或缓存中查找，暂时硬编码
                .setEntityRid("default")
                .setType("PLAYER")
                .setPrefab("player_default")
                .setPosition(src.getPosition())
                .setRotation(src.getRotation())
                // component 字段暂不填充，可根据实际需要扩展
                .build();
    }
}