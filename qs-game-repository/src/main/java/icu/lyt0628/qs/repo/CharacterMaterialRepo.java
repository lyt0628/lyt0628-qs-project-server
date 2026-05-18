package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.item.CharacterMaterialModel;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface CharacterMaterialRepo extends ReactiveMongoRepository<CharacterMaterialModel, String> {
}
