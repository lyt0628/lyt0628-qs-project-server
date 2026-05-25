package icu.lyt0628.qs.core.service.entity;


import icu.lyt0628.qs.model.interact.NosuchInteractableNpcException;
import icu.lyt0628.qs.repo.InteractableNpcRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

/**
 * 定时更姓
 */
@Service
public class InteractableNpcServiceImpl
        implements InteractableNpcService {
    private final InteractableNpcRepo interactableNpcRepo;

    public InteractableNpcServiceImpl(InteractableNpcRepo interactableNpcRepo) {
        this.interactableNpcRepo = interactableNpcRepo;
    }

    @Override
    public Mono<icu.lyt0628.qs.model.entity.InteractableNpc> getByEntityRid(String entityRid) {
        return interactableNpcRepo.findByEntityRid(entityRid)
                .switchIfEmpty(Mono.error(new NosuchInteractableNpcException(entityRid)));
    }
}
