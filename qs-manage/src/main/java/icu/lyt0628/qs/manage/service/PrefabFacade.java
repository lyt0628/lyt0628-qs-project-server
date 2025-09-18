package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.prefab.Prefab;
import reactor.core.publisher.Mono;

/**
 * 为一些常见预制体组合创建
 */
public interface PrefabFacade {
    /**
     * 创建一个 Samurai Agent 类型的 AI 预制体，
     * TODO 设定详细数值
     */
    Mono<Prefab> createSamuraiAgent(String prefabId);
}
