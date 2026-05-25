package top.kzre.negame.world.spawn;


import reactor.core.publisher.Mono;

public interface SpawnSource {
    Mono<SpawnResult> query(SpawnContext context);

    boolean isDirty(SpawnContext context);

    void reset();
}