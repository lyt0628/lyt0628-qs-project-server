package icu.lyt0628.qs.core.client.spawn;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

public class LayeredSpawnSource implements SpawnSource {

    private final List<SpawnSource> sources = new ArrayList<>();

    public void register(SpawnSource source) {
        if (source != null) {
            sources.add(source);
        }
    }

    public void unregister(SpawnSource source) {
        if (source != null) {
            sources.remove(source);
        }
    }

    @Override
    public Mono<SpawnResult> query(SpawnContext context) {
        if (sources.isEmpty()) {
            return Mono.just(new SpawnResult(List.of(), List.of()));
        }
        // 按注册顺序依次查询每个源，收集所有 SpawnResult，然后合并
        return Flux.fromIterable(sources)
                .flatMap(source -> source.query(context))   // 每个源返回 Mono<SpawnResult>
                .collectList()                              // 收集为 List<SpawnResult>
                .map(SpawnUtils::mergeResults);             // 使用工具类合并
    }

    @Override
    public boolean isDirty(SpawnContext context) {
        return sources.stream().anyMatch(s -> s.isDirty(context));
    }
}