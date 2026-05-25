package icu.lyt0628.qs.core.service.entity;

import icu.lyt0628.qs.model.entity.Entity;
import icu.lyt0628.qs.model.entity.NoSuchEntityException;
import icu.lyt0628.qs.repo.EntityRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class EntityServiceImpl implements EntityService {
    private final EntityRepo entityRepo;

    public EntityServiceImpl(EntityRepo entityRepo) {
        this.entityRepo = entityRepo;
    }

    @Override
    public Mono<Entity> getById(String entityId) {
        return entityRepo.findById(entityId)
                .switchIfEmpty(Mono.error(new NoSuchEntityException(entityId)));
    }
}
