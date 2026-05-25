package icu.lyt0628.qs.core.service.entity;

import icu.lyt0628.qs.model.entity.NoSuchEntityException;
import icu.lyt0628.qs.model.entity.PickableItem;
import icu.lyt0628.qs.repo.PickableItemRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class PickableItemServiceImpl implements PickableItemService {
    private final PickableItemRepo pickableItemRepo;

    public PickableItemServiceImpl(PickableItemRepo pickableItemRepo) {
        this.pickableItemRepo = pickableItemRepo;
    }

    @Override
    public Mono<PickableItem> getByEntityRid(String entityRid) {
        return pickableItemRepo.findByEntityRid(entityRid)
                .switchIfEmpty(Mono.error(new NoSuchEntityException(entityRid)));
    }
}
