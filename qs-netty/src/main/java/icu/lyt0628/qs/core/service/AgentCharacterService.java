package icu.lyt0628.qs.core.service;

import icu.lyt0628.qs.core.model.AgentCharacterInstance;
import icu.lyt0628.qs.model.agent.AgentCharacterModel;
import icu.lyt0628.qs.model.entity.AgentCharacter;
import reactor.core.publisher.Mono;

public interface AgentCharacterService {
    Mono<AgentCharacter> getAgentCharacter(String entityRid);

    Mono<AgentCharacterModel> getAgentCharacterModel(String classId);

    Mono<AgentCharacterInstance> getAgentCharacterInstance(String entityRid);
}
