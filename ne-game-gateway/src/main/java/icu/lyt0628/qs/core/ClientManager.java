package icu.lyt0628.qs.core;


import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

import java.util.Optional;

/**
 * 管理所有客户端Entity.
 */
public interface ClientManager {
    void registerClient(Entity client);

    void unregisterClient(String key);

    void unregisterClient(Entity client);

    @Deprecated
    Mono<Entity> getReactively(String key);

    @Deprecated
    Entity get(String key);

    Optional<Entity> findClient(String id);
}
