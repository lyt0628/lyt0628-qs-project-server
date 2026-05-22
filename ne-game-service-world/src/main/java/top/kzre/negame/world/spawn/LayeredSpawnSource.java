package top.kzre.negame.world.spawn;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

public class LayeredSpawnSource implements SpawnSource {

    private final List<SpawnSource> sources = new ArrayList<>();

    public void register(SpawnSource source) {
        if (source != null && !sources.contains(source)) {
            sources.add(source);
        }
    }

    public void unregister(SpawnSource source) {
        sources.remove(source);
    }

    @Override
    public Mono<SpawnResult> query(SpawnContext context) {
        if (sources.isEmpty()) {
            return Mono.just(new SpawnResultImpl(List.of(), List.of()));
        }
        // 并行查询所有源（或 concat 顺序），收集结果后用工具类合并
        return Flux.fromIterable(sources)
                .flatMap(source -> source.query(context))
                .collectList()
                .map(SpawnUtils::mergeResults);
    }

    @Override
    public boolean isDirty(SpawnContext context) {
        return sources.stream().anyMatch(s -> s.isDirty(context));
    }

    @Override
    public void reset() {
        sources.forEach(SpawnSource::reset);
    }

    public List<SpawnSource> getSources() {
        return new ArrayList<>(sources);
    }
}