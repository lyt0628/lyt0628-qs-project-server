package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.prefab.Prefab;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface PrefabRepo extends ReactiveMongoRepository<Prefab, String> {
}
