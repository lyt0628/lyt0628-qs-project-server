package icu.lyt0628.qs.core.resource_manager;

import reactor.core.publisher.Mono;

public interface ResourceManager {
    <T> Mono<T> load(String key, Class<T> type);
}
