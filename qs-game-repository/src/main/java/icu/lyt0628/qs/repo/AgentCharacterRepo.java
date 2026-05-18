package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.entity.AgentCharacter;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface AgentCharacterRepo extends ReactiveMongoRepository<AgentCharacter, String> {
    Mono<AgentCharacter> findByEntityRid(String entityRid);
}
