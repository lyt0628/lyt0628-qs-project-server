package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.item.WeaponModel;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface WeaponModelRepo extends ReactiveMongoRepository<WeaponModel, String> {
}
