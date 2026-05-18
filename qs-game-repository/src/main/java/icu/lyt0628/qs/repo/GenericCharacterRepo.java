package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.entity.GenericCharacter;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface GenericCharacterRepo extends ReactiveMongoRepository<GenericCharacter, String> {
    Mono<GenericCharacter> findByEntityRid(String entityRid);
}
