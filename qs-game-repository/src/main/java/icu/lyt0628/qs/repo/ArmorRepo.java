package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.item.Armor;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface ArmorRepo extends ReactiveMongoRepository<Armor, String> {
}
