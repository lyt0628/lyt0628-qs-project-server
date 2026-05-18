package icu.lyt0628.qs.core.service;

import icu.lyt0628.qs.core.model.AgentCharacterInstance;
import icu.lyt0628.qs.model.agent.AgentCharacterModel;
import icu.lyt0628.qs.model.entity.AgentCharacter;
import icu.lyt0628.qs.repo.AgentCharacterModelRepo;
import icu.lyt0628.qs.repo.AgentCharacterRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class AgentCharacterServiceImpl implements AgentCharacterService {

    private final AgentCharacterModelRepo agentCharacterModelRepo;
    private final AgentCharacterRepo agentCharacterRepo;

    public AgentCharacterServiceImpl(AgentCharacterModelRepo agentCharacterModelRepo, AgentCharacterRepo agentCharacterRepo) {
        this.agentCharacterModelRepo = agentCharacterModelRepo;
        this.agentCharacterRepo = agentCharacterRepo;
        log.info("AgentCharacterServiceImpl initialized");
    }

    @Override
    public Mono<AgentCharacter> getAgentCharacter(String entityRid) {

        log.debug("Fetching AgentCharacter by entityRid: {}", entityRid);
        return agentCharacterRepo.findByEntityRid(entityRid)
                .switchIfEmpty(Mono.error(new Exception("AgentCharacter not found: " + entityRid)))
                .doOnNext(ac -> log.info("AgentCharacter found: entityRid={}, classId={}, level={}",
                        entityRid, ac.getClassId(), ac.getLevel()))
                .doOnError(e -> log.error("Error fetching AgentCharacter for entityRid: {}", entityRid, e));
    }

    @Override
    public Mono<AgentCharacterModel> getAgentCharacterModel(String classId) {
        log.debug("Fetching AgentCharacterModel by classId: {}", classId);
        return agentCharacterModelRepo.findById(classId)
                .switchIfEmpty(Mono.error(new Exception("AgentCharacterModel not found: " + classId)))
                .doOnNext(model -> log.info("AgentCharacterModel found: classId={}, characterId={}",
                        classId, model.getCharacterId()))
                .doOnError(e -> log.error("Error fetching AgentCharacterModel for classId: {}", classId, e));
    }

    @Override
    public Mono<AgentCharacterInstance> getAgentCharacterInstance(String entityRid) {
        log.debug("Building AgentCharacterInstance for entityRid: {}", entityRid);
        return getAgentCharacter(entityRid)
                .flatMap(agentCharacter -> {
                    log.debug("Resolved AgentCharacter: classId={}, level={}", agentCharacter.getClassId(), agentCharacter.getLevel());
                    return getAgentCharacterModel(agentCharacter.getClassId())
                            .map(model -> {
                                AgentCharacterInstance instance = new AgentCharacterInstance(
                                        model.getCharacterId(),
                                        agentCharacter.getLevel(),
                                        model.getScript(),
                                        model.getActions()
                                );
                                log.info("AgentCharacterInstance built successfully: entityRid={}, characterId={}, level={}",
                                        entityRid, instance.characterId(), instance.level());
                                return instance;
                            });
                })
                .doOnError(e -> log.error("Failed to build AgentCharacterInstance for entityRid: {}", entityRid, e));
    }
}