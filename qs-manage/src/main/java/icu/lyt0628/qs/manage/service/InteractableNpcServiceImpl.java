package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.interact.InteractableNpc;
import icu.lyt0628.qs.model.interact.Interaction;
import icu.lyt0628.qs.repo.InteractableNpcRepo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Service
public class InteractableNpcServiceImpl
    implements InteractableNpcService {
    private final InteractableNpcRepo interactableNpcRepo;

    public InteractableNpcServiceImpl(InteractableNpcRepo interactableNpcRepo) {
        this.interactableNpcRepo = interactableNpcRepo;
    }

    @Override
    public Mono<InteractableNpc> createInteractableNpc(InteractableNpc npc) {
        for (Interaction interaction : npc.getInteractions()) {
            if(StringUtils.isBlank(interaction.getId())){
                interaction.setId(UUID.randomUUID().toString());
            }
        }
        return interactableNpcRepo.save(npc);
    }

    @Override
    public Mono<InteractableNpc> addInteractionAtLast(String id, Interaction interaction) {
        return null;
    }

    @Override
    public Mono<InteractableNpc> addInteractionAtFirst(String id, Interaction interaction) {
        return null;
    }

    @Override
    public Mono<InteractableNpc> addInteractionAfter(String id, String preId, Interaction interaction) {
        return null;
    }

    @Override
    public Mono<InteractableNpc> addInteractionBefore(String id, String sucId, Interaction interaction) {
        return null;
    }
}
