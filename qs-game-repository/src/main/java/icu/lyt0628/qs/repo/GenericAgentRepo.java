package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.entity.GenericAgent;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface GenericAgentRepo extends ReactiveMongoRepository<GenericAgent, String> {
}
