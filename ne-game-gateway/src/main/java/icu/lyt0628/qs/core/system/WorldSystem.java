package icu.lyt0628.qs.core.system;

import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

/**
 * 大世界中一的般功能
 */
public interface WorldSystem {
    /**
     * 重置大世界
     */
    Mono<Void> resetWorld(Entity client);
}
