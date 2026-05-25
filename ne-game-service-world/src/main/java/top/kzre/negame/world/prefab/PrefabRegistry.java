package top.kzre.negame.world.prefab;

import top.kzre.negame.world.prefab.model.Prefab;

import java.util.Optional;

public interface PrefabRegistry {
    Optional<Prefab> get(String prefabId);

    void register(String prefabId, Prefab prefab);
}