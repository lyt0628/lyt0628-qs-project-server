package top.kzre.negame.world.spawn;

import icu.lyt0628.physics.api.math.Vector3;
import reactor.core.publisher.Mono;

import java.util.List;

public interface EntitySpawnManager {
    /**
     * 触发一次普通生成刷新（由 WorldInstance 传入当前玩家位置）
     */
    void flush(List<Vector3> concernPositions);

    /**
     * 异步刷新并等待完成
     */
    Mono<Void> flushAsync(List<Vector3> concernPositions);

    void reset();

    /**
     * 销毁所有实体，在世界销毁前调用
     */
    void destroyAllEntities();

    void addSpawnSource(SpawnSource source);

    void removeSpawnSource(SpawnSource source);

}