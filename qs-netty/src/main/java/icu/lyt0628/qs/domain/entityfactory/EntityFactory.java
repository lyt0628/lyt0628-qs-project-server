package icu.lyt0628.qs.domain.entityfactory;

import reactor.core.publisher.Mono;

/**
 * 实体工厂，负责生产实体.
 * 主要有几个可能的主导者来Spawn 实体
 * 1. 世界默认配置，默认要产生的Npc， 怪物刷新之类的
 * 2. 故事线，故事线需要用到的角色或是实体
 * 3. 特定领域，像是玩家，玩家角色，由玩家模块控制角色生成
 */
public interface EntityFactory {
    /**
     * 在服务器上，所有可能异步的都需要使用 响应式.
     * 初始化实体，要做到可重入才行
     */
    Mono<Void> initializeEntity(EntityContext meta);
}
