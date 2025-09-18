package icu.lyt0628.qs.global;


import icu.lyt0628.qs.common.ecs.Entity;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 用户需要严格管理生命周期，所以单独管理
 */
public interface ClientManager {
    void registerClient(Entity client);
    void unregisterClient(String key);
    void unregisterClient(Entity client);
    Mono<Entity> getReactively(String key);
    Entity get(String key);
    Flux<Entity> getAllReactively();
}
