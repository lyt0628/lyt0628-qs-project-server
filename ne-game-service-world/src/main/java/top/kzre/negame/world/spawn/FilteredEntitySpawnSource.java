package top.kzre.negame.world.spawn;

import reactor.core.publisher.Mono;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class FilteredEntitySpawnSource implements SpawnSource {

    private final Set<String> deadEntityIds = new HashSet<>();
    private final LayeredSpawnSource source = new LayeredSpawnSource();
    private volatile boolean dirty = true;  // 初始为 true，确保首次查询

    /**
     * 向内部组合源添加一个子源。
     */
    public void addSpawnSource(SpawnSource spawnSource) {
        source.register(spawnSource);
        dirty = true;
    }

    /**
     * 记录一个已死亡的实体 ID（不会再次生成）。
     */
    public void addDeadEntityId(String entityId) {
        deadEntityIds.add(entityId);
        dirty = true;
    }


    public void reset() {
        deadEntityIds.clear();
        dirty = true;
        source.reset();
    }

    @Override
    public Mono<SpawnResult> query(SpawnContext context) {
        dirty = false;
        return source.query(context)
                .map(result -> {
                    List<SpawnTask> filtered = result.spawns().stream()
                            .filter(task -> !deadEntityIds.contains(task.getEntityId()))
                            .collect(Collectors.toList());
                    return new SpawnResultImpl(filtered, result.despawns());
                });
    }

    @Override
    public boolean isDirty(SpawnContext context) {
        return dirty || source.isDirty(context);
    }
}