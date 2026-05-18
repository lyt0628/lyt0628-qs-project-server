package icu.lyt0628.qs.core.client.spawn;


import icu.lyt0628.physics.api.math.Vector3;
import reactor.core.publisher.Mono;

/**
 * 负责实体级别的Spawn任务
 */
public interface SpawnService {

     /**
      * 刷新spawn数据
      */
     Mono<Void> flush();

     /**
      * 重置大世界。 刷新所有monster。
      * PS，monster的血量回复自己控制，spawn 不管管理具体的刷新数据，
      * 如果有需要自己刷新实体数据的家伙在，请独立去订阅消息
      *
      * TODO 提供刷新点的消息
      */
     void reset();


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
