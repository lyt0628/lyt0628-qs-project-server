package icu.lyt0628.qs.repo;


import icu.lyt0628.qs.model.entity.InteractableNpc;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface InteractableNpcRepo
        extends ReactiveMongoRepository<InteractableNpc, String> {
    Mono<InteractableNpc> findByEntityRid(String entityRid);
}
