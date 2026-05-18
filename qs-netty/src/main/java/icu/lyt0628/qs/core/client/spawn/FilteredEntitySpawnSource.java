package icu.lyt0628.qs.core.client.spawn;

import reactor.core.publisher.Mono;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class FilteredEntitySpawnSource implements SpawnSource {

    private final Set<String> deadEntityIds = new HashSet<>();
    private final LayeredSpawnSource source = new LayeredSpawnSource();
    private boolean dirty;

    public void addDeadEntityId(String entityId) {
        deadEntityIds.add(entityId);
        dirty = true;
    }

    public void reset() {
        deadEntityIds.clear();
        dirty = true;
    }

    public void addSpawnSource(SpawnSource spawnSource) {
        this.source.register(spawnSource);
        dirty = true;
    }

    @Override
    public Mono<SpawnResult> query(SpawnContext context) {
        dirty = false;
        return source.query(context)
                .map(result -> {
                    List<SpawnTask> filteredSpawns = result.spawns().stream()
                            .filter(task -> !deadEntityIds.contains(task.getEntityId()))
                            .collect(Collectors.toList());
                    return new SpawnResult(filteredSpawns, result.despawns());
                });
    }

    @Override
    public boolean isDirty(SpawnContext context) {
        return dirty || source.isDirty(context);
    }
}