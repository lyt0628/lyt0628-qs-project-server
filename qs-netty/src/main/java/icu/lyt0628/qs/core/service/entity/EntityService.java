package icu.lyt0628.qs.core.service.entity;


import icu.lyt0628.qs.model.entity.Entity;
import reactor.core.publisher.Mono;

public interface EntityService {
    Mono<Entity> getById(String entityId);
}
