package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.resourcemanager.ResourceLocation;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface ResourceLocationRepo extends ReactiveMongoRepository<ResourceLocation, String> {
    Mono<ResourceLocation> findByIdAndResourceType(String id, String resourceType);
}
