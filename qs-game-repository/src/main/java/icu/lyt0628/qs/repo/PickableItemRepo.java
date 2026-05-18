package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.entity.PickableItem;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface PickableItemRepo extends ReactiveMongoRepository<PickableItem, String> {
    Mono<PickableItem> findByEntityRid(String entityRid);
}
