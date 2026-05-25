package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.performance.Performance;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

public interface PerformanceRepo
        extends ReactiveMongoRepository<Performance, String> {
    Flux<Performance> findAllByParentId(String parentId);
}
