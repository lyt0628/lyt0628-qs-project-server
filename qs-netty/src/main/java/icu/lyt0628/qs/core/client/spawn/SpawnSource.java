package icu.lyt0628.qs.core.client.spawn;

import reactor.core.publisher.Mono;

/**
 * 查询 Spawn 条目的的数据源
 * 这个使用装饰器正好
 * 因为客户端不主导Spawn 所以这个接口只有服务器有
 *
 * @see StorySpawnSource
 * @see PlayerSpawnSource
 * @see SpawnConfigSpawnSource
 */
public interface SpawnSource {
    /**
     * 根据上下文查询某个源提供的Spawn信息，将会和
     * 内存中的 SpawnTask Diff，比对出需要被DeSpawn
     * 和Spawn的实体
     *
     * Spawn Patch用后置处理器就合适了
     * 对于可能产生异步的情况一定要使用响应式
     */
    Mono<SpawnResult> query(SpawnContext context);

    /**
     * spawn 数据源的数据是否得到更新
     */
    boolean isDirty(SpawnContext context);
}
