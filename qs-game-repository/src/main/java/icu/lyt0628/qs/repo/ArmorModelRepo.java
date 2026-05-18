package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.item.ArmorModel;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface ArmorModelRepo extends ReactiveMongoRepository<ArmorModel, String> {
}
