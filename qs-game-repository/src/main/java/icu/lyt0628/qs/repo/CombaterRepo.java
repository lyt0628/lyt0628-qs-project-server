package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.combat.Combater;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface CombaterRepo extends ReactiveMongoRepository<Combater, String> {
}
