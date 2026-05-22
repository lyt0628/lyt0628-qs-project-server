package top.kzre.negame.world.prefab;

import top.kzre.negame.world.prefab.model.Prefab;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class DefaultPrefabRegistry implements PrefabRegistry {
    private final Map<String, Prefab> cache = new ConcurrentHashMap<>();

    @Override
    public Optional<Prefab> get(String prefabId) {
        return Optional.ofNullable(cache.get(prefabId));
    }

    @Override
    public void register(String prefabId, Prefab prefab) {
        cache.put(prefabId, prefab);
    }
}