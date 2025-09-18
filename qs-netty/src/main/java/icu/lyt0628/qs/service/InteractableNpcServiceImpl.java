package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.interact.InteractableNpc;
import icu.lyt0628.qs.model.interact.NosuchInteractableNpcException;
import icu.lyt0628.qs.repo.InteractableNpcRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class InteractableNpcServiceImpl
    implements InteractableNpcService{
    private final InteractableNpcRepo interactableNpcRepo;

    public InteractableNpcServiceImpl(InteractableNpcRepo interactableNpcRepo) {
        this.interactableNpcRepo = interactableNpcRepo;
    }

    @Override
    public Mono<InteractableNpc> getNpcByEntityRid(String entityRid) {
        return interactableNpcRepo.findByEntityRid(entityRid)
                .switchIfEmpty(Mono.error(new NosuchInteractableNpcException(entityRid)));
    }
}
