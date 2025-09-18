package icu.lyt0628.qs.client.spawn;


import icu.lyt0628.physics.api.math.Vector3;
import reactor.core.publisher.Mono;

/**
 * 负责实体级别的Spawn任务
 */
public interface SpawnService {

     /**
      * 两种情况会向客户端更新 spawn 数据，
      */
     Mono<Void> flush();
     Mono<Void> destroyAllEntities();
     /**
      * 世界关注位置，也就是玩家位置
      */
     void setConcernPosition(Vector3 position);

     /**
      * 添加Spawn数据源
      */
     void addSpawnSource(SpawnSource source);
     void removeSpawnSource(SpawnSource source);
}
