package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.item.WeaponInstance;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface WeaponInstanceRepo extends ReactiveMongoRepository<WeaponInstance, String> {
}
