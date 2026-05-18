package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.item.EquipmentMaterialModel;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface EquipmentMaterialRepo extends ReactiveMongoRepository<EquipmentMaterialModel, String> {
}
