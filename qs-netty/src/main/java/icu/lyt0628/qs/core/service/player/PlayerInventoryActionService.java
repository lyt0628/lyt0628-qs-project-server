package icu.lyt0628.qs.core.service.player;

import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

public interface PlayerInventoryActionService {
    Mono<Void> dropItem(Entity client, String itemId, int amount);

    /**
     * 使用道具的最终位置
     */
    Mono<Void> useProp(Entity client, String itemId);
}
