package icu.lyt0628.qs.core.system;

import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

/**
 * 玩家拾取物品的处理程序
 */
public interface PickableItemSystem {
    Mono<Void> pickup(Entity client, String entityId);
}
