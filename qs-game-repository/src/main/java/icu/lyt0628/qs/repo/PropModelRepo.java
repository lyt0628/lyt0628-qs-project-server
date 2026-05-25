package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.item.PropModel;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface PropModelRepo extends ReactiveMongoRepository<PropModel, String> {
}
