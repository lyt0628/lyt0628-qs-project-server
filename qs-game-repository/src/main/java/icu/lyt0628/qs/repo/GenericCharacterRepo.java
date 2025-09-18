package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.entity.GenericCharacter;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface GenericCharacterRepo extends ReactiveMongoRepository<GenericCharacter, String> {
}
