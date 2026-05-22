package top.kzre.negame.world.world;

import icu.lyt0628.physics.api.math.Vector3;
import io.grpc.stub.StreamObserver;
import top.kzre.negame.world.entity.EntityManager;
import top.kzre.negame.worldgrpc.proto.WorldEvent;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * 管理世界内所有玩家的连接、实体ID及位置查询。
 */
public interface PlayerManager {

    void register(String playerId, StreamObserver<WorldEvent> observer, String entityId);

    void unregister(String playerId);

    void updateEntityId(String playerId, String newEntityId);

    Optional<StreamObserver<WorldEvent>> getObserver(String playerId);

    /** 返回在线玩家ID的不可变副本 */
    Set<String> getOnlinePlayerIds();

    /** 获取所有在线玩家的当前位置映射 (playerId → position) */
    Map<String, Vector3> getPlayerPositions(EntityManager entityManager);

    Optional<String> getPlayerEntityId(String playerId);

    boolean isEmpty();

    /** 获取或创建某个玩家的私有已知位置缓存（用于 AOI） */
    Map<String, Vector3> getOrCreateKnownPositions(String playerId);

    /** 移除某个玩家的已知位置缓存（玩家离线时调用） */
    void removeKnownPositions(String playerId);
}