package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.agent.AgentCharacterModel;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface AgentCharacterModelRepo extends ReactiveMongoRepository<AgentCharacterModel, String> {
}
