package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.combat.Combater;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface CombaterRepo extends ReactiveMongoRepository<Combater, String> {
}
