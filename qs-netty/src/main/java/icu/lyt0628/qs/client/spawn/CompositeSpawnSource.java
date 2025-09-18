package icu.lyt0628.qs.client.spawn;

import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;

public class CompositeSpawnSource implements SpawnSource {

    private final List<SpawnSource> sources = new ArrayList<>();
    public void register(SpawnSource source){
        if(source != null){
            sources.add(source);
        }
    }
    public void unregister(SpawnSource source){
        if(source != null){
            sources.remove(source);
        }
    }

    @Override
    public Flux<SpawnTask> query(SpawnContext context) {
        return Flux.fromIterable(sources).flatMap(s->s.query(context));

    }

    @Override
    public boolean isDirty(SpawnContext context) {
        return sources.stream().anyMatch(s->s.isDirty(context));
    }
}
