package icu.lyt0628.qs.core.resource_manager;

import icu.lyt0628.qs.model.resourcemanager.ResourceLocation;
import icu.lyt0628.qs.repo.ResourceLocationRepo;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * 用mongodb 储存资源配置的资源定位器
 */
@Component
public class MongoDBResourceLocator implements ResourceLocator{
    private final ResourceLocationRepo resourceLocationRepo;

    public MongoDBResourceLocator(ResourceLocationRepo resourceLocationRepo) {
        this.resourceLocationRepo = resourceLocationRepo;
    }

    @Override
    public String getId() {
        return "mongo";
    }

    @Override
    public Mono<ResourceLocation> locate(String key, Class<?> type) {
        return resourceLocationRepo.findByIdAndResourceType(key, type.getName());
    }
}