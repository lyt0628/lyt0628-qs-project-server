package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.item.Weapon;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface WeaponRepo extends ReactiveMongoRepository<Weapon, String> {
}
