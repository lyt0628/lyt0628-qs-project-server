package icu.lyt0628.qs.service;


import icu.lyt0628.qs.model.entity.Entity;
import reactor.core.publisher.Mono;

public interface EntityService {
    Mono<Entity> getById(String entityId);
}
