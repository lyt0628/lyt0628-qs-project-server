package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.entity.SpawnConfig;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface SpawnConfigRepo extends ReactiveMongoRepository<SpawnConfig, String> {
}
