package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.prefab.PrefabBehaviourType;
import icu.lyt0628.qs.model.prefab.BehaviourModel;
import icu.lyt0628.qs.model.prefab.Prefab;
import icu.lyt0628.qs.model.prefab.Transform;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PrefabService {
    /**
     * 保存预制体和他的预设组件
     */
    Mono<Prefab> createPrefab(Prefab prefab);
    Mono<Prefab> addComponent(String prefabId, BehaviourModel component);

    Flux<Prefab> getAllPrefab();
    Mono<Prefab> getPrefabById(String prefabId);

    /**
     * 简单组件直接用方法添加
     */
    Mono<Prefab> addKinematicCharacterController(String prefabId);
    Mono<Prefab> removeComponentsByType(String prefabId, PrefabBehaviourType type);

}
