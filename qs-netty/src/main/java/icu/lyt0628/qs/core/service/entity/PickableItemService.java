package icu.lyt0628.qs.core.service.entity;

import icu.lyt0628.qs.model.entity.PickableItem;
import reactor.core.publisher.Mono;

public interface PickableItemService {
    Mono<PickableItem> getByEntityRid(String entityRid);
}
